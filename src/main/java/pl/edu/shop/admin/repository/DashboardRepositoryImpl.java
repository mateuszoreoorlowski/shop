package pl.edu.shop.admin.repository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DashboardRepositoryImpl implements DashboardRepository {

    private final EntityManager em;

    @Override
    public long ordersLast30Days() {
        return ((Number) em.createNativeQuery("""
                  select count(*) from orders where created_at >= now() - interval '30 days'
                """).getSingleResult()).longValue();
    }

    @Override
    public List<Object[]> revenueLast30Days() {
        return em.createNativeQuery("""
                  select date_trunc('day', o.created_at)::date as day, sum(o.final_total) as revenue
                  from orders o
                  where o.created_at >= now() - interval '30 days'
                    and o.status <> 'CANCELLED'
                  group by day
                  order by day
                """).getResultList();
    }

    @Override
    public List<Object[]> topProductsLast30Days() {
        return em.createNativeQuery("""
                  select oi.product_id, oi.name_snapshot, sum(oi.quantity) as qty
                  from order_items oi
                  join orders o on o.id = oi.order_id
                  where o.created_at >= now() - interval '30 days'
                    and o.status <> 'CANCELLED'
                  group by oi.product_id, oi.name_snapshot
                  order by qty desc
                  limit 10
                """).getResultList();
    }
}
