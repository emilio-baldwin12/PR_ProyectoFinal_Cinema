-- 1. tabla de usuarios
create table usuario (
    id serial primary key,
    nombre varchar(50) not null,
    apellido varchar(50) not null,
    correo varchar(100) unique not null,
    password varchar(25) not null,
    telefono varchar(20),
    tipo_usuario varchar(20) default 'cliente'
);

-- 2. Tabla de películas )
create table if not exists pelicula (
    id serial primary key,
    titulo varchar(150) not null,
    descripcion text,
    genero varchar(50),
    duracion_minutos int not null,
    url_video varchar(500) not null,
    url_descarga varchar(500) not null,
    tamano_gb numeric(5,2) not null
);

-- 3. Tabla de salas
create table if not exists sala (
    id serial primary key,
    nombre varchar(100) not null,
    descripcion text,
    id_creador int not null,
    codigo_invitacion varchar(20) unique not null,
    foreign key (id_creador) references usuario(id) on delete cascade
);

-- 4. Miembros de la sala
create table if not exists sala_miembro (
    id_sala int not null,
    id_usuario int not null,
    rol_en_sala varchar(20) default 'miembro',
    primary key (id_sala, id_usuario),
    foreign key (id_sala) references sala(id) on delete cascade,
    foreign key (id_usuario) references usuario(id) on delete cascade
);

-- 5. Tabla de canales
create table if not exists canal (
    id serial primary key,
    id_sala int not null,
    nombre varchar(50) not null,
    tipo varchar(20) not null,
    foreign key (id_sala) references sala(id) on delete cascade
);

-- 6. Tabla de mensajes
create table if not exists mensaje (
    id serial primary key,
    id_canal int not null,
    id_usuario int not null,
    contenido text not null,
    foreign key (id_canal) references canal(id) on delete cascade,
    foreign key (id_usuario) references usuario(id) on delete cascade
);

-- 7. Tabla de llamadas / transmisiones
create table if not exists llamada (
    id serial primary key,
    id_canal int not null,
    id_usuario_inicio int not null,
    id_pelicula int,
    estado varchar(20) default 'activa',
    foreign key (id_canal) references canal(id) on delete cascade,
    foreign key (id_usuario_inicio) references usuario(id) on delete cascade,
    foreign key (id_pelicula) references pelicula(id) on delete set null
);

-- 8. Tabla de descargas
create table if not exists descarga (
    id serial primary key,
    id_usuario int not null,
    id_pelicula int not null,
    estado varchar(20) default 'pendiente',
    foreign key (id_usuario) references usuario(id) on delete cascade,
    foreign key (id_pelicula) references pelicula(id) on delete cascade
);

--Eliminar usuarios viejos con hashes inválidos
DELETE FROM usuario WHERE password NOT LIKE '$2%';

Select * from Usuario;

ALTER TABLE usuario 
    ALTER COLUMN password TYPE VARCHAR(255),
    ALTER COLUMN nombre TYPE VARCHAR(50),
    ALTER COLUMN apellido TYPE VARCHAR(50),
    ALTER COLUMN correo TYPE VARCHAR(100),
    ALTER COLUMN telefono TYPE VARCHAR(20),
    ALTER COLUMN tipo_usuario TYPE VARCHAR(20);