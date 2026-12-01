-- F1. Lệnh CREATE TABLE promotions (xem đề). Chỉ tạo bảng promotions, không sửa bảng có sẵn.
create table promotions
(
    id               bigint auto_increment primary key,
    code             varchar(20) not null unique,
    discount_percent int         not null,
    movie_id         bigint null,
    valid_from       date        not null,
    valid_to         date        not null,
    created_at       timestamp   not null default current_timestamp,
    constraint chk_promotions_code_not_blank check (trim(code) <> ''),
    constraint chk_promotions_discount_range check ( discount_percent between 1 and 50),
    constraint chk_promotions_valid_date check ( valid_to > valid_from ),
    constraint fk_promotion_movie foreign key (movie_id) references movies (id)
);