create table workspaces (
    id uuid primary key,
    name varchar(120) not null,
    category varchar(60) not null,
    timezone varchar(80) not null,
    currency varchar(10) not null,
    locale varchar(20) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table users (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    full_name varchar(120) not null,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    role varchar(30) not null check (role in ('owner', 'admin')),
    is_active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table products (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    name varchar(120) not null,
    description varchar(500),
    base_sku varchar(80) not null,
    category varchar(60) not null,
    is_active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_products_workspace_base_sku unique (workspace_id, base_sku)
);

create table product_variants (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    product_id uuid not null references products(id),
    sku varchar(120) not null,
    attribute_snapshot text not null,
    price numeric(19, 2) not null,
    cost numeric(19, 2) not null,
    stock_on_hand integer not null,
    is_active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_variants_workspace_sku unique (workspace_id, sku),
    constraint ck_variants_stock_non_negative check (stock_on_hand >= 0),
    constraint ck_variants_price_non_negative check (price >= 0),
    constraint ck_variants_cost_non_negative check (cost >= 0)
);

create table customers (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    full_name varchar(120) not null,
    email varchar(255),
    phone varchar(40) not null,
    address varchar(255),
    notes varchar(500),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create index idx_customers_workspace_phone on customers (workspace_id, phone);
create index idx_customers_workspace_email on customers (workspace_id, email);

create table sales (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    customer_id uuid not null references customers(id),
    status varchar(30) not null check (status in ('pending', 'paid', 'shipped', 'cancelled', 'refunded')),
    origin varchar(30) not null check (origin in ('admin', 'whatsapp', 'external')),
    subtotal numeric(19, 2) not null,
    total numeric(19, 2) not null,
    currency varchar(10) not null,
    approved_at timestamp with time zone,
    created_by uuid not null references users(id),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint ck_sales_total_non_negative check (total >= 0),
    constraint ck_sales_subtotal_non_negative check (subtotal >= 0)
);

create index idx_sales_workspace_status_created_at on sales (workspace_id, status, created_at desc);

create table sale_items (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    sale_id uuid not null references sales(id),
    variant_id uuid not null references product_variants(id),
    quantity integer not null,
    unit_price numeric(19, 2) not null,
    line_total numeric(19, 2) not null,
    created_at timestamp with time zone not null,
    constraint ck_sale_items_quantity_positive check (quantity > 0),
    constraint ck_sale_items_unit_price_non_negative check (unit_price >= 0),
    constraint ck_sale_items_line_total_non_negative check (line_total >= 0)
);

create table payment_reviews (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    sale_id uuid not null references sales(id),
    payment_method varchar(30) not null check (payment_method in ('deposit_slip', 'cash')),
    evidence_url varchar(500),
    bank_account_reference varchar(120),
    submitted_amount numeric(19, 2) not null,
    submitted_date date not null,
    review_status varchar(30) not null check (review_status in ('pending_review', 'approved', 'rejected')),
    review_notes varchar(500),
    reviewed_by uuid references users(id),
    reviewed_at timestamp with time zone,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uk_payment_reviews_sale unique (sale_id)
);

create index idx_payment_reviews_workspace_status_created_at on payment_reviews (workspace_id, review_status, created_at desc);

create table inventory_movements (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    variant_id uuid not null references product_variants(id),
    movement_type varchar(40) not null check (movement_type in ('manual_adjustment', 'sale_approved', 'restock', 'correction')),
    quantity integer not null,
    reason varchar(255) not null,
    reference_type varchar(60),
    reference_id uuid,
    created_by uuid not null references users(id),
    created_at timestamp with time zone not null,
    constraint ck_inventory_movements_quantity_non_zero check (quantity <> 0)
);

create index idx_inventory_movements_workspace_variant_created_at on inventory_movements (workspace_id, variant_id, created_at desc);

create table alerts (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    alert_type varchar(40) not null,
    entity_type varchar(40) not null,
    entity_id uuid not null,
    status varchar(30) not null,
    message varchar(255) not null,
    created_at timestamp with time zone not null,
    resolved_at timestamp with time zone
);

create table audit_logs (
    id uuid primary key,
    workspace_id uuid not null references workspaces(id),
    actor_user_id uuid not null references users(id),
    action varchar(80) not null,
    entity_type varchar(60) not null,
    entity_id uuid not null,
    before_payload text,
    after_payload text,
    created_at timestamp with time zone not null
);

create index idx_audit_logs_workspace_created_at on audit_logs (workspace_id, created_at desc);
