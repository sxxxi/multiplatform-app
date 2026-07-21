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

CREATE TABLE IF NOT EXISTS engineOperatingHours(
    id INTEGER PRIMARY KEY,
    rpm_min INTEGER NOT NULL,
    rpm_max INTEGER NOT NULL,
    op_code BLOB NOT NULL,
    unit_id INTEGER NOT NULL,
    format_id INTEGER NOT NULL,
    -- + Conversion Formula
    FOREIGN KEY (unit_id) REFERENCES dataUnit(id)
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

INSERT INTO engineOperatingHours(
    id,
    rpm_min,
    rpm_max,
    op_code,
    unit_id,
    format_id
) VALUES
(
    53249,
    0,
    1000,
    X'9091',
    10,
    11
),
(
    53250,
    1000,
    2000,
    X'9293',
    10,
    11
),
(
    53251,
    2000,
    3000,
    X'9495',
    10,
    11
),
(
    53252,
    3000,
    4000,
    X'9697',
    10,
    11
),
(
    53253,
    4000,
    5000,
    X'9899',
    10,
    11
),
(
    53254,
    5000,
    6000,
    X'9a9b',
    10,
    11
),
(
    53255,
    6000,
    7000,
    X'9c9d',
    10,
    11
),
(
    53256,
    0,
    7000,
    X'b0b1',
    10,
    11
),
(
    53257,
    0,
    7000,
    X'b2b3',
    10,
    11
),
(
    53258,
    0,
    7000,
    X'b4b5',
    10,
    11
);

CREATE TABLE IF NOT EXISTS diagnosis(
    id INTEGER PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS diagnosisRecord(
    id INTEGER PRIMARY KEY,
    diagnosis_id INTEGER NOT NULL,
    op_code BLOB NOT NULL,
    FOREIGN KEY (diagnosis_id) REFERENCES diagnosis(id)
);

CREATE TABLE IF NOT EXISTS diagnosisItem(
    id INTEGER PRIMARY KEY,
    code INTEGER UNIQUE NOT NULL,
    extra_message TEXT NOT NULL DEFAULT '',
    bit_idx INTEGER NOT NULL CHECK (bit_idx BETWEEN 0 AND 8),
    diagnosis_record_id INTEGER NOT NULL,
    display_id INTEGER NOT NULL,
    FOREIGN KEY (diagnosis_record_id) REFERENCES diagnosisRecord(id),
    FOREIGN KEY (display_id) REFERENCES diagnosisDisplay(id)
);

CREATE TABLE IF NOT EXISTS diagnosisDisplay(
    id INTEGER PRIMARY KEY,
    normal TEXT NOT NULL,
    irregular TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS ecuDiagnosisItem(
    id INTEGER PRIMARY KEY,
    check_code INTEGER NOT NULL,
    diagnosis_code INTEGER NOT NULL,
    FOREIGN KEY(check_code) REFERENCES sysData(check_code),
    FOREIGN KEY(diagnosis_code) REFERENCES diagnosisItem(code)
);

INSERT INTO diagnosisDisplay(id, normal, irregular) VALUES
(4097, 'Normal', 'Irregular'),
(4100, 'ON', 'OFF');

INSERT INTO diagnosis(id) VALUES
(40961), (40965), (40967), (40970), (40971), (40972), (40973), (40978),
(40980), (40981), (41005), (41006), (41007), (41010), (41011), (41012),
(41014), (41015), (41016), (41031), (41055), (41058);

INSERT INTO diagnosisRecord (id, diagnosis_id, op_code) VALUES
(1, 41012, x'86'),      -- Cam position sensor
(2, 41014, x'81'),      -- TPS
(3, 41016, x'80'),
(4, 41016, x'83'),
(5, 40972, x'85'),      -- Engine shut-off switch
(6, 40978, x'84');      -- Engine temperature sensor

INSERT INTO diagnosisItem(
    code, bit_idx, diagnosis_record_id, display_id
) VALUES
(15, 1, 6, 4097),
(17, 7, 1, 4097),
(44, 3, 6, 4100),

-- TPS
(124, 3, 41014, 4097),
(125, 4, 41014, 4097),
(126, 5, 41014, 4097),
(127, 6, 41014, 4097),
(128, 7, 41014, 4097);

INSERT INTO ecuDiagnosisItem(
    check_code, diagnosis_code
) VALUES
(49, 15),
(49, 17),
(49, 44),
(49, 124),
(49, 125),
(49, 126),
(49, 127),
(49, 128);
