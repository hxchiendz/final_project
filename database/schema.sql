-- Database Supabase (PostgreSQL) cho he thong dat mon nha hang
create table menu_items (
  id int primary key,
  name text not null,
  price int not null check (price > 0)
);
create table orders (
  id bigint generated always as identity primary key,
  table_no int not null,
  status text not null default 'Moi dat',
  total int not null default 0,
  created_at timestamptz not null default now()
);
create table order_items (
  order_id bigint not null references orders(id) on delete cascade,
  menu_id int not null references menu_items(id),
  qty int not null check (qty > 0),
  primary key (order_id, menu_id)
);
create index on order_items(menu_id);

insert into menu_items values
 (1,'Pho bo',45000),(2,'Bun cha',40000),(3,'Com tam',35000),
 (4,'Banh mi',20000),(5,'Tra da',5000),(6,'Ca phe sua',25000);

-- Bat RLS, cho phep server (publishable key) doc/ghi cac bang can thiet
alter table menu_items enable row level security;
alter table orders enable row level security;
alter table order_items enable row level security;
create policy "doc menu" on menu_items for select to anon using (true);
create policy "doc don" on orders for select to anon using (true);
create policy "tao don" on orders for insert to anon with check (true);
create policy "doi trang thai" on orders for update to anon using (true) with check (true);
create policy "doc mon cua don" on order_items for select to anon using (true);
create policy "them mon vao don" on order_items for insert to anon with check (true);
