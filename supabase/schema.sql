-- =============================================
-- Supabase Schema for Banking App
-- Custom Auth with JWT (pgjwt + pgcrypto)
-- Execute this in Supabase SQL Editor
-- =============================================

create extension if not exists pgcrypto;
create extension if not exists pgjwt;

-- =============================================
-- 1. Tables
-- =============================================

create table app_users (
  id uuid primary key default gen_random_uuid(),
  email text unique not null,
  password_hash text not null,
  created_at timestamptz default now()
);

create index idx_app_users_email on app_users(email);

create table refresh_tokens (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references app_users(id) on delete cascade not null,
  token_hash text not null,
  expires_at timestamptz not null,
  created_at timestamptz default now()
);

create index idx_refresh_tokens_user on refresh_tokens(user_id);

create table accounts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references app_users(id) not null,
  name text not null,
  type text not null check (type in ('checking', 'savings', 'credit')),
  balance_cents bigint not null default 0,
  currency text not null default 'RUB',
  created_at timestamptz default now()
);

create table transactions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references app_users(id) not null,
  type text not null check (type in ('payment', 'transfer', 'deposit')),
  amount_cents bigint not null,
  currency text not null default 'RUB',
  timestamp bigint not null default (extract(epoch from now()) * 1000)::bigint,
  description text not null,
  from_account_id uuid references accounts(id),
  to_account_id uuid references accounts(id),
  merchant text,
  status text not null default 'completed',
  created_at timestamptz default now()
);

create table transfers (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references app_users(id) not null,
  from_account_id uuid references accounts(id) not null,
  to_account_id uuid references accounts(id) not null,
  amount_cents bigint not null check (amount_cents > 0),
  idempotency_key text unique not null,
  status text not null default 'completed',
  created_at timestamptz default now()
);

create index idx_accounts_user_id on accounts(user_id);
create index idx_transactions_user_id on transactions(user_id);
create index idx_transactions_timestamp on transactions(timestamp desc);
create index idx_transfers_user_id on transfers(user_id);
create index idx_transfers_idempotency on transfers(idempotency_key);

-- =============================================
-- 2. JWT helper (MUST be defined before RLS policies that use it)
-- =============================================

create or replace function get_jwt_user_id()
returns uuid as $$
declare
  claims json;
begin
  claims := current_setting('request.jwt.claims', true)::json;
  return (claims->>'user_id')::uuid;
exception
  when others then return null;
end;
$$ language plpgsql stable security definer;

create or replace function generate_jwt(p_user_id uuid)
returns text as $$
declare
  v_secret text;
begin
  select decrypted_secret into v_secret
  from vault.decrypted_secrets
  where name = 'app_jwt_secret'
  limit 1;

  if v_secret is null then
    v_secret := current_setting('app.settings.jwt_secret', true);
  end if;

  if v_secret is null then
    raise exception 'JWT secret not configured';
  end if;

  return sign(
    json_build_object(
      'user_id', p_user_id,
      'iat', extract(epoch from now())::int,
      'exp', extract(epoch from now() + interval '1 hour')::int,
      'role', 'authenticated'
    ),
    v_secret
  );
end;
$$ language plpgsql security definer;

-- =============================================
-- 3. RLS (defined AFTER get_jwt_user_id)
-- =============================================

alter table app_users enable row level security;
alter table refresh_tokens enable row level security;
alter table accounts enable row level security;
alter table transactions enable row level security;
alter table transfers enable row level security;
-- app_users, refresh_tokens, transfers: no policies = deny all direct access

-- accounts & transactions: users can SELECT their own rows via PostgREST
create policy "Users read own accounts" on accounts
  for select using (get_jwt_user_id() = user_id);

create policy "Users read own transactions" on transactions
  for select using (get_jwt_user_id() = user_id);

-- =============================================
-- 4. Auth RPC functions
-- =============================================

create or replace function register_user(p_email text, p_password text)
returns json as $$
declare
  v_user_id uuid;
begin
  insert into app_users (email, password_hash)
  values (lower(trim(p_email)), crypt(p_password, gen_salt('bf', 10)))
  returning id into v_user_id;

  perform seed_demo_data(v_user_id);

  return json_build_object('user_id', v_user_id, 'email', lower(trim(p_email)));
exception
  when unique_violation then
    raise exception 'User with this email already exists';
end;
$$ language plpgsql security definer;

create or replace function login_user(p_email text, p_password text)
returns json as $$
declare
  v_user app_users%rowtype;
  v_jwt text;
  v_refresh uuid;
begin
  select * into v_user from app_users where email = lower(trim(p_email));

  if not found then
    raise exception 'Invalid email or password';
  end if;

  if v_user.password_hash != crypt(p_password, v_user.password_hash) then
    raise exception 'Invalid email or password';
  end if;

  v_jwt := generate_jwt(v_user.id);

  v_refresh := gen_random_uuid();
  insert into refresh_tokens (user_id, token_hash, expires_at)
  values (v_user.id, crypt(v_refresh::text, gen_salt('bf', 8)), now() + interval '30 days');

  delete from refresh_tokens where user_id = v_user.id and expires_at < now();

  return json_build_object(
    'access_token', v_jwt,
    'refresh_token', v_refresh,
    'user_id', v_user.id,
    'expires_in', 3600
  );
end;
$$ language plpgsql security definer;

create or replace function refresh_session(p_user_id uuid, p_refresh_token text)
returns json as $$
declare
  v_token refresh_tokens%rowtype;
  v_jwt text;
  v_new_refresh uuid;
begin
  select * into v_token from refresh_tokens
  where user_id = p_user_id
    and token_hash = crypt(p_refresh_token, token_hash)
    and expires_at > now()
  limit 1;

  if not found then
    delete from refresh_tokens where user_id = p_user_id;
    raise exception 'Invalid or expired refresh token';
  end if;

  delete from refresh_tokens where id = v_token.id;
  v_new_refresh := gen_random_uuid();
  insert into refresh_tokens (user_id, token_hash, expires_at)
  values (p_user_id, crypt(v_new_refresh::text, gen_salt('bf', 8)), now() + interval '30 days');

  v_jwt := generate_jwt(p_user_id);

  return json_build_object(
    'access_token', v_jwt,
    'refresh_token', v_new_refresh,
    'user_id', p_user_id,
    'expires_in', 3600
  );
end;
$$ language plpgsql security definer;

create or replace function logout_user(p_user_id uuid)
returns void as $$
begin
  delete from refresh_tokens where user_id = p_user_id;
end;
$$ language plpgsql security definer;

-- =============================================
-- 5. Transfer RPC
-- =============================================

create or replace function make_my_transfer(
  p_from_account_id uuid,
  p_to_account_id uuid,
  p_amount_cents bigint,
  p_idempotency_key text
)
returns json as $$
declare
  v_user_id uuid := get_jwt_user_id();
  v_transfer_id uuid;
  v_balance bigint;
  v_dest_user_id uuid;
  -- Deterministic lock order: smaller UUID first (prevents deadlocks)
  v_first_lock uuid := least(p_from_account_id, p_to_account_id);
  v_second_lock uuid := greatest(p_from_account_id, p_to_account_id);
begin
  if v_user_id is null then raise exception 'Unauthorized'; end if;

  if p_amount_cents <= 0 then
    raise exception 'Amount must be positive';
  end if;

  -- Idempotency
  select id into v_transfer_id from transfers where idempotency_key = p_idempotency_key;
  if found then
    return json_build_object('id', v_transfer_id, 'status', 'already_completed');
  end if;

  -- Lock both accounts in deterministic order (prevents deadlocks on mutual transfers)
  perform 1 from accounts where id = v_first_lock for update;
  perform 1 from accounts where id = v_second_lock for update;

  -- Verify source account belongs to user + check balance
  select balance_cents into v_balance
  from accounts where id = p_from_account_id and user_id = v_user_id;

  if not found then
    raise exception 'Source account not found';
  end if;

  if v_balance < p_amount_cents then
    raise exception 'Insufficient funds';
  end if;

  -- Verify destination exists, get its owner for recipient transaction
  select user_id into v_dest_user_id
  from accounts where id = p_to_account_id;

  if not found then
    raise exception 'Destination account not found';
  end if;

  -- Execute transfer
  insert into transfers (user_id, from_account_id, to_account_id, amount_cents, idempotency_key)
  values (v_user_id, p_from_account_id, p_to_account_id, p_amount_cents, p_idempotency_key)
  returning id into v_transfer_id;

  update accounts set balance_cents = balance_cents - p_amount_cents where id = p_from_account_id;
  update accounts set balance_cents = balance_cents + p_amount_cents where id = p_to_account_id;

  -- Sender transaction (debit)
  insert into transactions (user_id, type, amount_cents, description, from_account_id, to_account_id, status)
  values (v_user_id, 'transfer', -p_amount_cents, 'Исходящий перевод', p_from_account_id, p_to_account_id, 'completed');

  -- Recipient transaction (credit)
  insert into transactions (user_id, type, amount_cents, description, from_account_id, to_account_id, status)
  values (v_dest_user_id, 'transfer', p_amount_cents, 'Входящий перевод', p_from_account_id, p_to_account_id, 'completed');

  return json_build_object('id', v_transfer_id, 'status', 'completed');
end;
$$ language plpgsql security definer;

-- =============================================
-- 6. Seed demo data
-- =============================================

create or replace function seed_demo_data(p_user_id uuid)
returns void as $$
declare
  acc1_id uuid; acc2_id uuid; acc3_id uuid;
  now_ms bigint := (extract(epoch from now()) * 1000)::bigint;
  day_ms bigint := 86400000;
begin
  insert into accounts (user_id, name, type, balance_cents) values
    (p_user_id, 'Сберегательный', 'savings', 1523470) returning id into acc1_id;
  insert into accounts (user_id, name, type, balance_cents) values
    (p_user_id, 'Зарплатный', 'checking', 8742150) returning id into acc2_id;
  insert into accounts (user_id, name, type, balance_cents) values
    (p_user_id, 'Кредитная карта', 'credit', -420000) returning id into acc3_id;

  insert into transactions (user_id, type, amount_cents, timestamp, description, merchant, from_account_id, status) values
    (p_user_id, 'payment', -125000, now_ms - 3600000, 'Пятёрочка', 'Пятёрочка', acc2_id, 'completed'),
    (p_user_id, 'transfer', -1500000, now_ms - 3*3600000, 'Перевод Ивану П.', null, acc2_id, 'completed'),
    (p_user_id, 'deposit', 8500000, now_ms - day_ms, 'Зарплата ООО «Ромашка»', null, acc2_id, 'completed'),
    (p_user_id, 'payment', -349900, now_ms - day_ms - 2*3600000, 'Яндекс.Плюс', 'Яндекс', acc2_id, 'completed'),
    (p_user_id, 'payment', -89050, now_ms - 2*day_ms, 'Кофе', 'Stars Coffee', acc2_id, 'completed'),
    (p_user_id, 'transfer', 500000, now_ms - 2*day_ms - 5*3600000, 'Перевод от Марии К.', null, acc2_id, 'completed'),
    (p_user_id, 'payment', -210000, now_ms - 3*day_ms, 'Ozon', 'Ozon', acc2_id, 'completed'),
    (p_user_id, 'payment', -65000, now_ms - 3*day_ms - 3600000, 'Метро', 'Московский метрополитен', acc2_id, 'completed'),
    (p_user_id, 'deposit', 200000, now_ms - 4*day_ms, 'Кэшбэк за март', null, acc2_id, 'completed'),
    (p_user_id, 'payment', -780000, now_ms - 5*day_ms, 'Перекрёсток', 'Перекрёсток', acc2_id, 'completed');
end;
$$ language plpgsql security definer;

-- =============================================
-- 7. Realtime
-- =============================================
alter publication supabase_realtime add table transactions;
alter publication supabase_realtime add table accounts;
