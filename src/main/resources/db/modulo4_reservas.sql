-- ============================================================
--  AvesGest - Modulo 4: Gestion de Reservas ecoturisticas
--  Script de creacion de tablas (PostgreSQL).
--
--  Basado en el modelo relacional y el diccionario de datos del
--  documento del proyecto (secciones 9.5.5 y 9.5.6, Modulo 4).
--
--  Las reservas se hacen sobre las actividades del catalogo. Una
--  reserva registra el cliente, la fecha, el numero de personas y
--  el valor total (tarifa vigente x numero de personas). Al cancelar
--  una reserva se conserva en el historial con su motivo.
--
--  Orden de ejecucion:
--    1) Como superusuario postgres:   \i 00_crear_bd_usuario.sql
--    2) Conectarse como la app:        \c avesgest avesgest
--    3) Crear el inventario:           \i modulo2_inventario.sql
--    4) Crear las ventas:              \i modulo3_ventas.sql
--    5) Crear las reservas:            \i modulo4_reservas.sql
-- ============================================================


-- ============================================================
--  CATALOGO - estado de una reserva: ACTIVA o CANCELADA
-- ============================================================

CREATE TABLE IF NOT EXISTS estado_reserva (
    id_estado_reserva SMALLINT     PRIMARY KEY,
    nombre            VARCHAR(20)  NOT NULL UNIQUE   -- ACTIVA, CANCELADA
);


-- ============================================================
--  ACTIVIDAD - actividades ecoturisticas del catalogo
--  (diccionario ACTIVIDAD). Solo se reservan las activas con
--  tarifa y capacidad configuradas.
-- ============================================================

CREATE TABLE IF NOT EXISTS actividad (
    id_actividad   INTEGER       PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    nombre         VARCHAR(100)  NOT NULL UNIQUE,
    tipo_recorrido VARCHAR(50),
    descripcion    TEXT,
    tarifa         NUMERIC(10,2) CHECK (tarifa IS NULL OR tarifa > 0),
    capacidad      INTEGER       CHECK (capacidad IS NULL OR capacidad > 0),
    activa         BOOLEAN       NOT NULL DEFAULT TRUE
);


-- ============================================================
--  CLIENTE - persona que realiza la reserva (diccionario CLIENTE)
--  El documento es unico por cliente.
-- ============================================================

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INTEGER      PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    documento  VARCHAR(20)  NOT NULL UNIQUE,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20)
);


-- ============================================================
--  RESERVA - cabecera de cada reserva (diccionario RESERVA)
--  La tarifa se guarda al momento de reservar; el valor_total es
--  tarifa x numero_personas.
-- ============================================================

CREATE TABLE IF NOT EXISTS reserva (
    id_reserva        INTEGER       PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    id_actividad      INTEGER       NOT NULL REFERENCES actividad(id_actividad),
    id_cliente        INTEGER       NOT NULL REFERENCES cliente(id_cliente),
    id_usuario        INTEGER       REFERENCES usuario(id_usuario),      -- quien la registro
    id_estado_reserva SMALLINT      NOT NULL REFERENCES estado_reserva(id_estado_reserva),
    fecha             DATE          NOT NULL,                            -- fecha de la actividad
    numero_personas   INTEGER       NOT NULL CHECK (numero_personas > 0),
    tarifa            NUMERIC(10,2) NOT NULL CHECK (tarifa >= 0),        -- tarifa del momento
    valor_total       NUMERIC(12,2) NOT NULL CHECK (valor_total >= 0),
    fecha_registro    TIMESTAMP     NOT NULL DEFAULT now()
);


-- ============================================================
--  CANCELACION_RESERVA - motivo de cancelacion de una reserva
--  Relacion 1:1 con reserva (una reserva solo se cancela una vez).
-- ============================================================

CREATE TABLE IF NOT EXISTS cancelacion_reserva (
    id_cancelacion INTEGER   PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    id_reserva     INTEGER   NOT NULL UNIQUE REFERENCES reserva(id_reserva),
    id_usuario     INTEGER   REFERENCES usuario(id_usuario),   -- quien la cancelo
    motivo         TEXT      NOT NULL CHECK (length(trim(motivo)) > 0),
    fecha          TIMESTAMP NOT NULL DEFAULT now()
);


-- ============================================================
--  INDICES para las consultas del modulo (disponibilidad y listado)
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_reserva_fecha     ON reserva (fecha);
CREATE INDEX IF NOT EXISTS idx_reserva_estado    ON reserva (id_estado_reserva);
CREATE INDEX IF NOT EXISTS idx_reserva_actividad ON reserva (id_actividad);


-- ============================================================
--  CATALOGOS BASE
-- ============================================================

INSERT INTO estado_reserva (id_estado_reserva, nombre) VALUES
    (1, 'ACTIVA'),
    (2, 'CANCELADA')
ON CONFLICT (id_estado_reserva) DO NOTHING;


-- ============================================================
--  DATOS DE PRUEBA
--  Se cargan solo si la tabla actividad esta vacia, para que el
--  script pueda re-ejecutarse sin duplicar registros.
-- ============================================================

DO
$$
DECLARE
    v_id_av       INTEGER;   -- avistamiento de aves
    v_id_cafe     INTEGER;   -- experiencia de cafe
    v_id_sin      INTEGER;   -- actividad sin configurar
    v_id_cli1     INTEGER;
    v_id_cli2     INTEGER;
    v_id_reserva  INTEGER;
BEGIN
    IF EXISTS (SELECT 1 FROM actividad) THEN
        RETURN;
    END IF;

    -- -------------------------------------------------------
    -- Actividades del catalogo
    -- -------------------------------------------------------
    INSERT INTO actividad (nombre, tipo_recorrido, descripcion, tarifa, capacidad, activa)
    VALUES ('Avistamiento de aves', 'Senderismo guiado',
            'Recorrido matutino por senderos para observar aves nativas de la region.',
            45000, 12, TRUE)
    RETURNING id_actividad INTO v_id_av;

    INSERT INTO actividad (nombre, tipo_recorrido, descripcion, tarifa, capacidad, activa)
    VALUES ('Experiencia de cafe', 'Tour de finca',
            'Recorrido por el cultivo y cata de cafe especial de origen.',
            35000, 8, TRUE)
    RETURNING id_actividad INTO v_id_cafe;

    -- Actividad activa pero sin tarifa ni capacidad (no reservable)
    INSERT INTO actividad (nombre, tipo_recorrido, descripcion, tarifa, capacidad, activa)
    VALUES ('Caminata nocturna', 'Senderismo nocturno',
            'Actividad en preparacion, pendiente de configurar tarifa y capacidad.',
            NULL, NULL, TRUE)
    RETURNING id_actividad INTO v_id_sin;

    -- -------------------------------------------------------
    -- Clientes
    -- -------------------------------------------------------
    INSERT INTO cliente (documento, nombre, telefono)
    VALUES ('1012345678', 'Laura Gomez', '3001112233')
    RETURNING id_cliente INTO v_id_cli1;

    INSERT INTO cliente (documento, nombre, telefono)
    VALUES ('1023456789', 'Carlos Ruiz', '3104445566')
    RETURNING id_cliente INTO v_id_cli2;

    -- -------------------------------------------------------
    -- Reserva 1: ACTIVA para avistamiento de aves (4 personas)
    -- -------------------------------------------------------
    INSERT INTO reserva (id_actividad, id_cliente, id_usuario, id_estado_reserva,
                         fecha, numero_personas, tarifa, valor_total, fecha_registro)
    VALUES (v_id_av, v_id_cli1, NULL, 1,
            CURRENT_DATE + 7, 4, 45000, 4 * 45000, now());

    -- -------------------------------------------------------
    -- Reserva 2: ACTIVA para experiencia de cafe (2 personas)
    -- -------------------------------------------------------
    INSERT INTO reserva (id_actividad, id_cliente, id_usuario, id_estado_reserva,
                         fecha, numero_personas, tarifa, valor_total, fecha_registro)
    VALUES (v_id_cafe, v_id_cli2, NULL, 1,
            CURRENT_DATE + 3, 2, 35000, 2 * 35000, now());

    -- -------------------------------------------------------
    -- Reserva 3: CANCELADA para avistamiento (quedo en el historial)
    -- -------------------------------------------------------
    INSERT INTO reserva (id_actividad, id_cliente, id_usuario, id_estado_reserva,
                         fecha, numero_personas, tarifa, valor_total, fecha_registro)
    VALUES (v_id_av, v_id_cli2, NULL, 2,
            CURRENT_DATE + 10, 3, 45000, 3 * 45000, now())
    RETURNING id_reserva INTO v_id_reserva;

    INSERT INTO cancelacion_reserva (id_reserva, id_usuario, motivo, fecha)
    VALUES (v_id_reserva, NULL,
            'El cliente solicito la cancelacion por cambio de planes.', now());
END
$$;
