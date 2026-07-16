PRAGMA user_version = 1;

CREATE TABLE IF NOT EXISTS sysData (
    check_code INTEGER PRIMARY KEY NOT NULL
);

CREATE TABLE IF NOT EXISTS engineParam (
    engine_param_id INTEGER PRIMARY KEY NOT NULL,
    page INTEGER NOT NULL DEFAULT 0,
    op_code BLOB NOT NULL ,
    unit_id INTEGER NOT NULL,
    format_id INTEGER NOT NULL,
    conversion_mode INTEGER CHECK (conversion_mode IN (1, 2, 16, 4, 128)) NOT NULL,
    FOREIGN KEY (format_id) REFERENCES displayFormat(id),
    FOREIGN KEY (unit_id) REFERENCES dataUnit(id)
);

-- 201.sntdb: フォーマット
CREATE TABLE IF NOT EXISTS displayFormat (
    id INTEGER PRIMARY KEY NOT NULL,
    format TEXT NOT NULL
);

-- 801.sntdb: 単位
CREATE TABLE IF NOT EXISTS dataUnit (
    id INTEGER PRIMARY KEY NOT NULL,
    unit TEXT NOT NULL
);


-- Relationship tables --
CREATE TABLE IF NOT EXISTS sysDataEngineParams(
    id INTEGER PRIMARY KEY,
    sys_data_id INTEGER NOT NULL,
    engine_param_id INTEGER NOT NULL,
    FOREIGN KEY (sys_data_id) REFERENCES sysData (check_code),
    FOREIGN KEY (engine_param_id) REFERENCES engineParam (engine_param_id)
);

INSERT INTO displayFormat(id, format)
VALUES
    (0, '%2.0f'),
    (1, '%3.0f'),
    (2, '%4.0f'),
    (3, '%5.1f'),
    (4, '%5.2f'),
    (5, '%5.3f'),
    (6, '%5.4f'),
    (7, '%4.1f'),
    (8, '%4.2f'),
    (9, '%6.1f'),
    (10, '%6.2f'),
    (11, '%1.0f'),
    (12, '%6.3f'),
    (13, '%3.1f'),
    (14, '%3.2f'),
    (15, '%4.3f'),
    (16, '%5.0f');


INSERT INTO dataUnit (id, unit)
VALUES
    (0, '**********'),
    (1, '        '),
    (2, 'r/min'),
    (3, 'MPa'),
    (4, 'hPa'),
    (5, 'deg'),
    (6, 'V'),
    (7, 'ms'),
    (8, '°C'),
    (9, '°F'),
    (10, 'h'),
    (11, 'Min'),
    (12, 'inHg'),
    (13, 'psi'),
    (14, '%'),
    (15, '0:OFF 1:ON'),
    (16, 'hPa'),
    (17, 'kPa'),
    (18, 'sec'),
    (19, 'times'),
    (20, 'step'),
    (21, 'km/h'),
    (22, 'mph'),
    (23, 'l/h'),
    (24, 'Gal/h'),
    (25, 'gph'),
    (26, 'h'),
    (27, 'ft'),
    (28, 'A'),
    (29, 'A'),
    (30, 'm/sec'),
    (31, 'rad'),
    (32, 'rad/sec'),
    (65535, '""');


INSERT INTO engineParam(
    engine_param_id,
    page,
    op_code,
    conversion_mode,
    unit_id,
    format_id
) VALUES
(
    40,
    0,
    X'00000203',
    1,
    17,
    14
),
(
    41,
    0,
    X'00000203',
    1,
    12,
    14
);

INSERT INTO sysData (
    check_code
) VALUES (
    49
);

INSERT INTO sysDataEngineParams(sys_data_id, engine_param_id)
VALUES
    (49, 40),
    (49, 41);
