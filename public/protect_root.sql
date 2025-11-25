create function protect_root() returns trigger
    language plpgsql
as
$$
begin
    if old.name = 'root' then
        if TG_OP = 'DELETE' then
            raise exception 'Удаление "root" запрещено';
        elsif TG_OP = 'UPDATE' then
            raise exception 'Изменение "root" запрещено';
        end if;
    end if;

    if TG_OP = 'INSERT' and new.name = 'root' then
        raise exception 'имя "root" зарезервировано и не может быть создано';
    end if;

    return new;
end;
$$;

alter function protect_root() owner to postgres;

