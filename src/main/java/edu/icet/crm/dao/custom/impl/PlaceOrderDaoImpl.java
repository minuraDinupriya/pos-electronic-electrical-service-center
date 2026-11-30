package edu.icet.crm.dao.custom.impl;

import edu.icet.crm.dao.custom.PlaceOrderDao;
import edu.icet.crm.dao.util.HibernateUtil;
import edu.icet.crm.dto.OrderDetailsDto;
import edu.icet.crm.dto.PlaceOrderDto;
import edu.icet.crm.entity.CustomerEntity;
import edu.icet.crm.entity.ItemsEntity;
import edu.icet.crm.entity.OrdersEntity;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.logging.Logger;

public class PlaceOrderDaoImpl implements PlaceOrderDao {
    private static final Logger LOGGER = Logger.getLogger(PlaceOrderDaoImpl.class.getName());

    @Override
    public String getLastOrderId() {
        return findLastId("SELECT o.orderId FROM OrdersEntity o "
                + "ORDER BY cast(substring(o.orderId, 4, length(o.orderId)) as integer) DESC");
    }

    @Override
    public String getLastCustomerId() {
        return findLastId("SELECT c.customerId FROM CustomerEntity c "
                + "ORDER BY cast(substring(c.customerId, 4, length(c.customerId)) as integer) DESC");
    }

    @Override
    public String getLastItemId() {
        return findLastId("SELECT i.itemId FROM ItemsEntity i "
                + "ORDER BY cast(substring(i.itemId, 4, length(i.itemId)) as integer) DESC");
    }

    private String findLastId(String hql) {
        try (Session session = HibernateUtil.getSession()) {
            return session.createQuery(hql, String.class).setMaxResults(1).uniqueResult();
        } catch (RuntimeException e) {
            LOGGER.warning(() -> "Could not look up the latest repair ID (" + e.getClass().getSimpleName() + ").");
            return null;
        }
    }

    @Override
    public boolean save(PlaceOrderDto placeOrderDto) {
        boolean committed = false;
        try (Session session = HibernateUtil.getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                CustomerEntity customerEntity = new CustomerEntity(
                        placeOrderDto.getCustomerId(),
                        placeOrderDto.getCustomerName(),
                        placeOrderDto.getEmail(),
                        placeOrderDto.getContactNumber()
                );
                session.save(customerEntity);

                OrdersEntity ordersEntity = new OrdersEntity(
                        placeOrderDto.getOrderId(),
                        placeOrderDto.getDate(),
                        placeOrderDto.getNote(),
                        "PENDING"
                );
                ordersEntity.setCustomer(customerEntity);
                session.save(ordersEntity);

                for (OrderDetailsDto dto : placeOrderDto.getOrderDetailsDtoList()) {
                    ItemsEntity itemsEntity = new ItemsEntity(
                            dto.getItemCode(),
                            dto.getItemName(),
                            dto.getCategory(),
                            "PENDING"
                    );
                    itemsEntity.setOrder(ordersEntity);
                    session.save(itemsEntity);
                }

                transaction.commit();
                committed = true;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        } catch (RuntimeException e) {
            LOGGER.warning(() -> "Could not finish saving the repair order (" + e.getClass().getSimpleName() + ").");
        }
        return committed;
    }
}
