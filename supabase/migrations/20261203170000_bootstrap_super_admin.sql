-- Promotion securisee du compte principal MASIA
do $$
begin
    if not exists (
        select 1
        from auth.users
        where id = 'e55115e7-75e3-4433-8908-9f06ac92b4ac'
          and email = 'scherifyaya8@gmail.com'
    ) then
        raise exception 'Compte principal introuvable ou adresse incorrecte';
    end if;

    if exists (
        select 1
        from public.profiles
        where role = 'SUPER_ADMIN'
          and id <> 'e55115e7-75e3-4433-8908-9f06ac92b4ac'
    ) then
        raise exception 'Un autre SUPER_ADMIN existe deja';
    end if;

    update public.profiles
    set role = 'SUPER_ADMIN',
        active = true
    where id = 'e55115e7-75e3-4433-8908-9f06ac92b4ac';

    if not found then
        raise exception 'Profil introuvable';
    end if;
end;
$$;
