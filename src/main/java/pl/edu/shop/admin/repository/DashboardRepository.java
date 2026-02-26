package pl.edu.shop.admin.repository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DashboardRepository {

    @Query(value = """
              select count(*) from orders
              where created_at >= now() - interval '30 days'
            """, nativeQuery = true)
    long ordersLast30Days();

    @Query(value = """
              select date_trunc('day', o.created_at)::date as day,
                     sum(o.final_total) as revenue
              from orders o
              where o.created_at >= now() - interval '30 days'
                and o.status <> 'CANCELLED'
              group by day
              order by day
            """, nativeQuery = true)
    List<Object[]> revenueLast30Days();

    @Query(value = """
              select oi.product_id, oi.name_snapshot, sum(oi.quantity) as qty
              from order_items oi
              join orders o on o.id = oi.order_id
              where o.created_at >= now() - interval '30 days'
                and o.status <> 'CANCELLED'
              group by oi.product_id, oi.name_snapshot
              order by qty desc
              limit 10
            """, nativeQuery = true)
    List<Object[]> topProductsLast30Days();
}
