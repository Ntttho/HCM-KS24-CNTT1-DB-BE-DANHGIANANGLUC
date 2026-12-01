-- F2. Doanh thu theo phòng chiếu (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
select r.name as roomname, count(distinct s.id) as so_suat, coalesce(sum(b.total_amount), 0) as doanh_thu
from rooms r
left join  showtimes s on r.id = s.room_id
left join bookings b on s.id = b.showtime_id and b.status = 'CONFIRMED'
group by r.id, r.name
order by doanh_thu desc , r.name asc ;