-- F3. Phim bán chạy (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
select m.title, count(b.id) as so_luot_dat,
       sum(b.quantity) as tong_ve
from movies m
join showtimes s on m.id = s.movie_id
join bookings b on s.id = b.showtime_id
where b.status = 'CONFIRMED'
group by m.id, m.title
having count(b.id) >= 2
order by tong_ve desc , m.title asc ;