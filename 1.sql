-- бд и данные для проекта (создавал локально)
create table worker
(
    id          bigserial primary key,
    name        varchar   not null
    salary      int       not null,
);


INSERT INTO public.worker
("name", salary)
VALUES('Name1', 1000);

INSERT INTO public.worker
("name", salary)
VALUES('Name2', 2000);

INSERT INTO public.worker
("name", salary)
VALUES('Name3', 17000);

-- Пример вызова:
http://localhost:8080/api/worker/1