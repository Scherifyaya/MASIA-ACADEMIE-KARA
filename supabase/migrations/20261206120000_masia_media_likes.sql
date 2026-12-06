-- Likes des publications MASIA ACADÉMIE KARA
-- Un like par installation et par média.

create table if not exists public.media_likes (
    media_id uuid not null
        references public.media(id) on delete cascade,
    visitor_id uuid not null,
    created_at timestamptz not null default now(),
    primary key (media_id, visitor_id)
);

alter table public.media_likes enable row level security;

-- Les visiteurs ne peuvent pas lire ou modifier directement cette table.
revoke all on public.media_likes from anon, authenticated;

-- Consultation sécurisée du statut et du nombre de likes.
create or replace function public.get_media_like_status(
    p_media_id uuid,
    p_visitor_id uuid
)
returns table (
    liked boolean,
    like_count bigint
)
language plpgsql
stable
security definer
set search_path = public, pg_temp
as $$
begin
    if p_media_id is null or p_visitor_id is null then
        raise exception 'Identifiant invalide';
    end if;

    if not exists (
        select 1
        from public.media
        where id = p_media_id
          and published = true
    ) then
        raise exception 'Publication indisponible';
    end if;

    return query
    select
        exists (
            select 1
            from public.media_likes
            where media_id = p_media_id
              and visitor_id = p_visitor_id
        ),
        count(*)
    from public.media_likes
    where media_id = p_media_id;
end;
$$;

-- Ajout ou retrait sécurisé d'un like.
create or replace function public.toggle_media_like(
    p_media_id uuid,
    p_visitor_id uuid
)
returns table (
    liked boolean,
    like_count bigint
)
language plpgsql
security definer
set search_path = public, pg_temp
as $$
begin
    if p_media_id is null or p_visitor_id is null then
        raise exception 'Identifiant invalide';
    end if;

    -- Verrouille la publication pour sérialiser les changements.
    perform 1
    from public.media
    where id = p_media_id
      and published = true
    for update;

    if not found then
        raise exception 'Publication indisponible';
    end if;

    if exists (
        select 1
        from public.media_likes
        where media_id = p_media_id
          and visitor_id = p_visitor_id
    ) then
        delete from public.media_likes
        where media_id = p_media_id
          and visitor_id = p_visitor_id;
    else
        insert into public.media_likes (media_id, visitor_id)
        values (p_media_id, p_visitor_id)
        on conflict (media_id, visitor_id) do nothing;
    end if;

    return query
    select
        exists (
            select 1
            from public.media_likes
            where media_id = p_media_id
              and visitor_id = p_visitor_id
        ),
        count(*)
    from public.media_likes
    where media_id = p_media_id;
end;
$$;

-- Seules les deux fonctions contrôlées sont accessibles aux visiteurs.
revoke all on function public.get_media_like_status(uuid, uuid)
from public;

revoke all on function public.toggle_media_like(uuid, uuid)
from public;

grant execute on function public.get_media_like_status(uuid, uuid)
to anon, authenticated;

grant execute on function public.toggle_media_like(uuid, uuid)
to anon, authenticated;
