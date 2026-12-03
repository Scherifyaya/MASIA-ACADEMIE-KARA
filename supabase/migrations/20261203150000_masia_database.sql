create extension if not exists pgcrypto;

-- PROFILS
create table if not exists public.profiles (
 id uuid primary key references auth.users(id) on delete cascade,
 full_name text not null default '',
 role text not null default 'VISITOR'
 check (role in ('SUPER_ADMIN','ADMIN','VISITOR')),
 active boolean not null default true,
 created_at timestamptz default now()
);

-- ACTUALITES
create table if not exists public.news (
 id uuid primary key default gen_random_uuid(),
 title text not null,
 content text,
 image_url text,
 category text default 'Actualite',
 published boolean default false,
 created_at timestamptz default now()
);

-- PHOTOS ET VIDEOS
create table if not exists public.media (
 id uuid primary key default gen_random_uuid(),
 title text not null,
 description text,
 media_url text not null,
 media_type text not null check (media_type in ('PHOTO','VIDEO')),
 category text,
 published boolean default false,
 created_at timestamptz default now()
);

-- EQUIPES
create table if not exists public.teams (
 id uuid primary key default gen_random_uuid(),
 name text not null,
 category text not null,
 description text,
 photo_url text,
 created_at timestamptz default now()
);

-- JOUEURS
create table if not exists public.players (
 id uuid primary key default gen_random_uuid(),
 team_id uuid references public.teams(id) on delete set null,
 full_name text not null,
 jersey_number integer,
 position text,
 photo_url text,
 birth_date date,
 created_at timestamptz default now()
);

-- STAFF
create table if not exists public.staff (
 id uuid primary key default gen_random_uuid(),
 full_name text not null,
 role text not null,
 description text,
 photo_url text,
 created_at timestamptz default now()
);

-- PALMARES
create table if not exists public.trophies (
 id uuid primary key default gen_random_uuid(),
 title text not null,
 competition text,
 year integer,
 description text,
 photo_url text,
 created_at timestamptz default now()
);

-- LIENS
create table if not exists public.links (
 id uuid primary key default gen_random_uuid(),
 title text not null,
 url text not null,
 description text,
 created_at timestamptz default now()
);

-- INFORMATIONS ACADEMIE
create table if not exists public.academy_info (
 id integer primary key default 1 check (id = 1),
 name text not null default 'MASIA ACADEMIE KARA',
 location text default 'Kara, Togo',
 founded_year integer default 2018,
 phone text default '+228 70 59 25 29',
 tiktok text default '@popchakk2paris1',
 updated_at timestamptz default now()
);

insert into public.academy_info (id)
values (1) on conflict (id) do nothing;

-- CREATION AUTOMATIQUE DU PROFIL VISITEUR
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
 insert into public.profiles (id, full_name, role)
 values (
   new.id,
   coalesce(new.raw_user_meta_data ->> 'full_name', ''),
   'VISITOR'
 );
 return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;

create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();

-- FONCTION DE VERIFICATION ADMIN
create or replace function public.is_academy_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
 select exists (
  select 1 from public.profiles
  where id = (select auth.uid())
  and role in ('SUPER_ADMIN','ADMIN')
  and active = true
 );
$$;

-- RLS
alter table public.profiles enable row level security;
alter table public.news enable row level security;
alter table public.media enable row level security;
alter table public.teams enable row level security;
alter table public.players enable row level security;
alter table public.staff enable row level security;
alter table public.trophies enable row level security;
alter table public.links enable row level security;
alter table public.academy_info enable row level security;

-- PROFILS : lecture personnelle uniquement
drop policy if exists profile_read_self on public.profiles;
create policy profile_read_self on public.profiles
for select to authenticated
using (id = (select auth.uid()));

-- Les utilisateurs ne peuvent pas modifier leurs rôles
drop policy if exists profile_update_self on public.profiles;
create policy profile_update_self on public.profiles
for update to authenticated
using (id = (select auth.uid()))
with check (id = (select auth.uid()));

-- Actualites et medias publies visibles par tous
drop policy if exists news_public_read on public.news;
create policy news_public_read on public.news
for select to anon, authenticated
using (published = true or public.is_academy_admin());

drop policy if exists news_admin_all on public.news;
create policy news_admin_all on public.news
for all to authenticated
using (public.is_academy_admin())
with check (public.is_academy_admin());

drop policy if exists media_public_read on public.media;
create policy media_public_read on public.media
for select to anon, authenticated
using (published = true or public.is_academy_admin());

drop policy if exists media_admin_all on public.media;
create policy media_admin_all on public.media
for all to authenticated
using (public.is_academy_admin())
with check (public.is_academy_admin());

-- Autres contenus consultables par tous
do $$
declare t text;
begin
 foreach t in array array['teams','players','staff','trophies','links','academy_info']
 loop
  execute format('drop policy if exists %I on public.%I', t || '_public_read', t);
  execute format(
   'create policy %I on public.%I for select to anon, authenticated using (true)',
   t || '_public_read', t
  );
  execute format('drop policy if exists %I on public.%I', t || '_admin_all', t);
  execute format(
   'create policy %I on public.%I for all to authenticated using (public.is_academy_admin()) with check (public.is_academy_admin())',
   t || '_admin_all', t
  );
 end loop;
end $$;

-- DROITS
grant usage on schema public to anon, authenticated;
grant select on all tables in schema public to anon, authenticated;
grant insert, update, delete on
 public.news, public.media, public.teams, public.players,
 public.staff, public.trophies, public.links, public.academy_info
to authenticated;
grant select, update on public.profiles to authenticated;
