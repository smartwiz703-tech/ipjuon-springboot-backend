-- ============================================================
-- 입주ON 데이터베이스 스키마 (MariaDB)
-- 실행 방법: mysql -u root -p ipjuon < schema.sql
-- ※ 물리 설계 기준: 외래 키 제약 미적용 (트래킹 부하 감소)
-- ============================================================

CREATE TABLE IF NOT EXISTS sites (
    id             VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    name           VARCHAR(100) NOT NULL,
    address        VARCHAR(200),
    total_units    INT,
    building_count INT,
    move_in_start  DATE,
    move_in_end    DATE,
    status         VARCHAR(20)  NOT NULL DEFAULT 'IN_PROGRESS',
    created_by     VARCHAR(100),
    updated_by     VARCHAR(100),
    created_at     DATETIME     NOT NULL DEFAULT NOW(),
    updated_at     DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS units (
    id            VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    site_id       VARCHAR(36)  NOT NULL,
    building_code VARCHAR(10)  NOT NULL,
    unit_number   VARCHAR(10)  NOT NULL,
    area          DECIMAL(6,2),
    unit_type     VARCHAR(10),
    status        VARCHAR(20)  NOT NULL DEFAULT 'VACANT',
    created_by    VARCHAR(100),
    updated_by    VARCHAR(100),
    created_at    DATETIME     NOT NULL DEFAULT NOW(),
    updated_at    DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW(),
    UNIQUE KEY uq_unit (site_id, building_code, unit_number)
);

CREATE TABLE IF NOT EXISTS residents (
    id                VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    unit_id           VARCHAR(36) NOT NULL UNIQUE,
    name              VARCHAR(20) NOT NULL,
    phone             VARCHAR(20) NOT NULL UNIQUE,
    car_number        VARCHAR(20),
    qr_issued         TINYINT(1)  NOT NULL DEFAULT 0,
    permit_approved   TINYINT(1)  NOT NULL DEFAULT 0,
    inspection_status VARCHAR(20) NOT NULL DEFAULT 'NOT_SCHEDULED',
    notify_notice     TINYINT(1)  NOT NULL DEFAULT 1,
    notify_payment    TINYINT(1)  NOT NULL DEFAULT 1,
    notify_defect     TINYINT(1)  NOT NULL DEFAULT 1,
    notify_event      TINYINT(1)  NOT NULL DEFAULT 1,
    notify_move_in    TINYINT(1)  NOT NULL DEFAULT 1,
    created_by        VARCHAR(100),
    updated_by        VARCHAR(100),
    created_at        DATETIME    NOT NULL DEFAULT NOW(),
    updated_at        DATETIME    NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS defects (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    receipt_no       VARCHAR(30)  NOT NULL UNIQUE,
    resident_id      VARCHAR(36)  NOT NULL,
    location         VARCHAR(100) NOT NULL,
    major_category   VARCHAR(30),
    mid_category     VARCHAR(30),
    minor_category   VARCHAR(30),
    guide_items      TEXT,
    photo_count      INT          NOT NULL DEFAULT 0,
    photo_data       TEXT,
    photo_paths      TEXT,
    is_urgent        TINYINT(1)   NOT NULL DEFAULT 0,
    status           VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',
    assigned_company VARCHAR(100),
    visit_date       DATETIME,
    completed_at     DATETIME,
    admin_memo       TEXT,
    created_by       VARCHAR(100),
    updated_by       VARCHAR(100),
    created_at       DATETIME     NOT NULL DEFAULT NOW(),
    updated_at       DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS defect_histories (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    defect_id   VARCHAR(36)  NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    description TEXT,
    changed_by  VARCHAR(100),
    created_by  VARCHAR(100),
    changed_at  DATETIME     NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS payments (
    id                  VARCHAR(36)   NOT NULL PRIMARY KEY DEFAULT (UUID()),
    resident_id         VARCHAR(36)   NOT NULL,
    title               VARCHAR(50)   NOT NULL,
    type                VARCHAR(20)   NOT NULL,
    base_amount         DECIMAL(15,0),
    extension_amount    DECIMAL(15,0),
    option_amount       DECIMAL(15,0),
    misc_amount         DECIMAL(15,0),
    percentage          INT,
    due_date            DATE          NOT NULL,
    paid_date           DATE,
    confirmation_number VARCHAR(50),
    status              VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    sort_order          INT           NOT NULL DEFAULT 0,
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    created_at          DATETIME      NOT NULL DEFAULT NOW(),
    updated_at          DATETIME      NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS moving_schedules (
    id                   VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    resident_id          VARCHAR(36) NOT NULL,
    type                 VARCHAR(20) NOT NULL,
    schedule_date        DATE        NOT NULL,
    time_slot            VARCHAR(30) NOT NULL,
    elevator_assignment  VARCHAR(10),
    moving_company       VARCHAR(100),
    moving_phone         VARCHAR(20),
    vehicle_number       VARCHAR(20),
    status               VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    memo                 TEXT,
    created_by           VARCHAR(100),
    updated_by           VARCHAR(100),
    created_at           DATETIME    NOT NULL DEFAULT NOW(),
    updated_at           DATETIME    NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS notices (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    site_id          VARCHAR(36),
    type             VARCHAR(20)  NOT NULL,
    title            VARCHAR(200) NOT NULL,
    content          TEXT         NOT NULL,
    attachment_paths TEXT,
    target_type      VARCHAR(30)  NOT NULL DEFAULT 'ALL_UNITS',
    delivery_method  VARCHAR(10)  NOT NULL DEFAULT 'PUSH',
    scheduled_at     DATETIME,
    status           VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    read_count       INT          NOT NULL DEFAULT 0,
    pinned           TINYINT(1)   NOT NULL DEFAULT 0,
    published        TINYINT(1)   NOT NULL DEFAULT 1,
    author_name      VARCHAR(50),
    created_by       VARCHAR(100),
    updated_by       VARCHAR(100),
    created_at       DATETIME     NOT NULL DEFAULT NOW(),
    updated_at       DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS notice_reads (
    id          VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    notice_id   VARCHAR(36) NOT NULL,
    resident_id VARCHAR(36) NOT NULL,
    created_by  VARCHAR(100),
    read_at     DATETIME    NOT NULL DEFAULT NOW(),
    UNIQUE KEY uq_notice_read (notice_id, resident_id)
);

CREATE TABLE IF NOT EXISTS vehicles (
    id            VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    resident_id   VARCHAR(36) NOT NULL,
    license_plate VARCHAR(20) NOT NULL,
    model         VARCHAR(50),
    qr_status     VARCHAR(20) NOT NULL DEFAULT 'NOT_ISSUED',
    qr_expiry     DATETIME,
    qr_code       TEXT,
    created_by    VARCHAR(100),
    updated_by    VARCHAR(100),
    created_at    DATETIME    NOT NULL DEFAULT NOW(),
    updated_at    DATETIME    NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS agreement_signatures (
    id             VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    resident_id    VARCHAR(36) NOT NULL,
    notice_id      VARCHAR(36) NOT NULL,
    signature_data TEXT,
    agreed         TINYINT(1)  NOT NULL DEFAULT 0,
    created_by     VARCHAR(100),
    signed_at      DATETIME    NOT NULL DEFAULT NOW(),
    UNIQUE KEY uq_agreement (resident_id, notice_id)
);

CREATE TABLE IF NOT EXISTS app_users (
    id               VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    email            VARCHAR(100) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    full_name        VARCHAR(50)  NOT NULL,
    phone            VARCHAR(20),
    active           TINYINT(1)   NOT NULL DEFAULT 1,
    assigned_site_id VARCHAR(36),
    created_by       VARCHAR(100),
    updated_by       VARCHAR(100),
    created_at       DATETIME     NOT NULL DEFAULT NOW(),
    updated_at       DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW()
);

CREATE TABLE IF NOT EXISTS user_roles (
    id         VARCHAR(36) NOT NULL PRIMARY KEY DEFAULT (UUID()),
    user_id    VARCHAR(36) NOT NULL,
    role       VARCHAR(30) NOT NULL,
    created_by VARCHAR(100),
    created_at DATETIME    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS inspections (
    id              VARCHAR(36)  NOT NULL PRIMARY KEY DEFAULT (UUID()),
    resident_id     VARCHAR(36)  NOT NULL,
    site_id         VARCHAR(36)  NOT NULL,
    schedule_date   DATE,
    time_slot       VARCHAR(30),
    status          VARCHAR(20)  NOT NULL DEFAULT 'NOT_SCHEDULED',
    checkin_time    DATETIME,
    memo            TEXT,
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    created_at      DATETIME     NOT NULL DEFAULT NOW(),
    updated_at      DATETIME     NOT NULL DEFAULT NOW() ON UPDATE NOW(),
    UNIQUE KEY uq_inspection_resident (resident_id)
);
