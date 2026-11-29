-- WarJen Barbershop verified Supabase schema & RLS reference
-- Matches tables actively used by the Android app.

create or replace function public.is_shop_staff()
returns boolean
language sql
security definer
stable
set search_path = ''
as $$
  select exists (
    select 1 from public.user_profiles
    where id::text = auth.uid()::text
      and role in ('admin', 'co_admin', 'barber')
  );
$$;

revoke all on function public.is_shop_staff() from public;
grant execute on function public.is_shop_staff() to authenticated;

-- 1. user_profiles (anonymous auth UID -> staff/customer role)
alter table public.user_profiles alter column email drop not null;
alter table public.user_profiles enable row level security;

drop policy if exists "Signed-in users can read user_profiles" on public.user_profiles;
create policy "Signed-in users can read user_profiles"
on public.user_profiles for select to authenticated
using (auth.uid() is not null);

drop policy if exists "Users can create own customer profile" on public.user_profiles;
create policy "Users can create own customer profile"
on public.user_profiles for insert to authenticated
with check (
  id::text = auth.uid()::text
  and role = 'customer'::text
  and assigned_chair is null
);

drop policy if exists "Admins can update roles" on public.user_profiles;
create policy "Admins can update roles"
on public.user_profiles for update to authenticated
using (public.is_shop_staff() and exists (select 1 from public.user_profiles p where p.id::text = auth.uid()::text and p.role in ('admin', 'co_admin')))
with check (public.is_shop_staff() and exists (select 1 from public.user_profiles p where p.id::text = auth.uid()::text and p.role in ('admin', 'co_admin')));

drop policy if exists "Users can delete own profile or admin" on public.user_profiles;
create policy "Users can delete own profile or admin"
on public.user_profiles for delete to authenticated
using (
  id::text = auth.uid()::text
  or exists (select 1 from public.user_profiles p where p.id::text = auth.uid()::text and p.role in ('admin', 'co_admin'))
);

-- 2. shop_queue_settings (singleton 'default')
create table if not exists public.shop_queue_settings (
  id text primary key default 'default',
  is_open boolean not null default true,
  est_wait_mins int not null default 15,
  base_cut_fee numeric(10,2) not null default 80,
  updated_at timestamptz not null default now()
);
alter table public.shop_queue_settings add column if not exists base_cut_fee numeric(10,2) not null default 80;
insert into public.shop_queue_settings (id, is_open, est_wait_mins)
values ('default', true, 15) on conflict (id) do nothing;
alter table public.shop_queue_settings enable row level security;

drop policy if exists "Authenticated read shop_queue_settings" on public.shop_queue_settings;
create policy "Authenticated read shop_queue_settings"
on public.shop_queue_settings for select to authenticated using (true);

drop policy if exists "Staff write shop_queue_settings" on public.shop_queue_settings;
create policy "Staff write shop_queue_settings"
on public.shop_queue_settings for all to authenticated
using (public.is_shop_staff())
with check (public.is_shop_staff());

-- 3. shop_queue_entries (one queue entry per customer UID)
create table if not exists public.shop_queue_entries (
  id text primary key,
  user_id text unique not null default auth.uid()::text,
  customer_name text not null,
  joined_at text not null,
  cut_style text not null default '',
  created_at timestamptz not null default now()
);
create unique index if not exists shop_queue_entries_user_id_uidx on public.shop_queue_entries (user_id);
alter table public.shop_queue_entries enable row level security;

drop policy if exists "Authenticated read shop_queue_entries" on public.shop_queue_entries;
create policy "Authenticated read shop_queue_entries"
on public.shop_queue_entries for select to authenticated using (true);

drop policy if exists "Users join own queue entry" on public.shop_queue_entries;
create policy "Users join own queue entry"
on public.shop_queue_entries for insert to authenticated
with check (user_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff delete queue entry" on public.shop_queue_entries;
create policy "Owner or staff delete queue entry"
on public.shop_queue_entries for delete to authenticated
using (user_id = auth.uid()::text or public.is_shop_staff());

-- 4. staff_clock_logs
create table if not exists public.staff_clock_logs (
  staff_id text primary key,
  staff_name text not null default '',
  role_label text not null default '',
  is_clocked_in boolean not null default false,
  clock_in_time text not null default '',
  clock_out_time text not null default '',
  updated_at timestamptz not null default now()
);
alter table public.staff_clock_logs enable row level security;

drop policy if exists "Clock logs read by staff or active barbers" on public.staff_clock_logs;
create policy "Clock logs read by staff or active barbers"
on public.staff_clock_logs for select to authenticated
using (
  public.is_shop_staff()
  or (is_clocked_in = true and lower(role_label) <> 'manager')
);

drop policy if exists "Staff write staff_clock_logs" on public.staff_clock_logs;
create policy "Staff write staff_clock_logs"
on public.staff_clock_logs for all to authenticated
using (public.is_shop_staff())
with check (public.is_shop_staff());

-- 5. client_profiles (owner UID or staff-managed walk-ins)
alter table public.client_profiles enable row level security;

drop policy if exists "Allow anon all client_profiles" on public.client_profiles;
drop policy if exists "Allow anon read client_profiles" on public.client_profiles;
drop policy if exists "Allow anon insert client_profiles" on public.client_profiles;
drop policy if exists "Allow anon update client_profiles" on public.client_profiles;
drop policy if exists "Allow anon delete client_profiles" on public.client_profiles;
drop policy if exists "Signed-in users can read client_profiles" on public.client_profiles;
drop policy if exists "Signed-in users can update client_profiles" on public.client_profiles;
drop policy if exists "Signed-in users can delete own or staff delete" on public.client_profiles;
drop policy if exists "Staff can insert client_profiles" on public.client_profiles;
drop policy if exists "Owner insert client_profiles" on public.client_profiles;
drop policy if exists "Owner update client_profiles" on public.client_profiles;
drop policy if exists "Owner delete client_profiles" on public.client_profiles;

drop policy if exists "Owner or staff read client_profiles" on public.client_profiles;
create policy "Owner or staff read client_profiles"
on public.client_profiles for select to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff insert client_profiles" on public.client_profiles;
create policy "Owner or staff insert client_profiles"
on public.client_profiles for insert to authenticated
with check (
  client_id = auth.uid()::text
  or (public.is_shop_staff() and client_id like 'c-%')
);

drop policy if exists "Owner or staff update client_profiles" on public.client_profiles;
create policy "Owner or staff update client_profiles"
on public.client_profiles for update to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff())
with check (client_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff delete client_profiles" on public.client_profiles;
create policy "Owner or staff delete client_profiles"
on public.client_profiles for delete to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff());

-- 6. appointments (owner UID or staff)
alter table public.appointments enable row level security;

drop policy if exists "Allow anon all appointments" on public.appointments;
drop policy if exists "Allow anon read appointments" on public.appointments;
drop policy if exists "Allow anon insert appointments" on public.appointments;
drop policy if exists "Allow anon update appointments" on public.appointments;
drop policy if exists "Allow anon delete appointments" on public.appointments;
drop policy if exists "Signed-in users can read appointments" on public.appointments;
drop policy if exists "Signed-in users can create appointments" on public.appointments;
drop policy if exists "Signed-in users can insert appointments" on public.appointments;
drop policy if exists "Signed-in users can update appointments" on public.appointments;
drop policy if exists "Signed-in users can delete appointments" on public.appointments;

drop policy if exists "Owner or staff read appointments" on public.appointments;
create policy "Owner or staff read appointments"
on public.appointments for select to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff insert appointments" on public.appointments;
create policy "Owner or staff insert appointments"
on public.appointments for insert to authenticated
with check (client_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff update appointments" on public.appointments;
create policy "Owner or staff update appointments"
on public.appointments for update to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff())
with check (client_id = auth.uid()::text or public.is_shop_staff());

drop policy if exists "Owner or staff delete appointments" on public.appointments;
create policy "Owner or staff delete appointments"
on public.appointments for delete to authenticated
using (client_id = auth.uid()::text or public.is_shop_staff());
