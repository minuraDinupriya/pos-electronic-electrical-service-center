package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.bo.custom.ItemsViewBo;
import edu.icet.crm.dao.DaoFactory;
import edu.icet.crm.dao.custom.ItemsViewDao;
import edu.icet.crm.dao.custom.OrdersViewDao;
import edu.icet.crm.dao.custom.PartDao;
import edu.icet.crm.dao.util.DaoType;
import edu.icet.crm.dto.ItemDto;
import edu.icet.crm.dto.PartDto;
import edu.icet.crm.entity.ItemsEntity;
import edu.icet.crm.entity.OrdersEntity;
import edu.icet.crm.mail.SmtpMailSender;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ItemsViewBoImpl implements ItemsViewBo {
    ItemsViewDao itemsViewDao= DaoFactory.getInstance().getDao(DaoType.ITEMS_VIEW_DAO);
    OrdersViewDao ordersViewDao=DaoFactory.getInstance().getDao(DaoType.ORDERS_VIEW_DAO);
    PartDao partDao=DaoFactory.getInstance().getDao(DaoType.PART_DAO);
    private final SmtpMailSender mailSender = new SmtpMailSender();


    @Override
    public List<ItemDto> getAllItems(){
        List<ItemDto> itemDtoList=new ArrayList<>();
        for (ItemsEntity itemsEntity:itemsViewDao.getAllItems()){
            itemDtoList.add(new ItemDto(
                    itemsEntity.getItemId(),
                    itemsEntity.getStatus(),
                    itemsEntity.getCategory(),
                    itemsEntity.getName(),
                    itemsEntity.getOrder().getOrderId()
            ));
        }
        return itemDtoList;
    }

    @Override
    public boolean deleteItem(String itemId) {
        return itemsViewDao.deleteItem(itemId);
    }

    @Override
    public boolean updateItemStatus(String itemId, String newStatus) {
        boolean updated = itemsViewDao.updateItemStatus(itemId, newStatus);
        if (updated) {
            checkAndUpdateOrderStatus(itemId);
        }
        return updated;
    }

    private void checkAndUpdateOrderStatus(String itemId) {
        String orderId = itemsViewDao.getOrderIdByItemId(itemId);
        if (orderId == null) {
            return;
        }
        int itemCount = itemsViewDao.getOrderItemCountByStatus(orderId, "COMPLETED");
        int totalItemCount = itemsViewDao.getTotalItemCountByOrderId(orderId);

        if (totalItemCount > 0 && itemCount == totalItemCount) {
            boolean orderUpdated = ordersViewDao.updateOrder(new OrdersEntity(orderId, "COMPLETED", null));
            if (orderUpdated) {
                sendEmailToCustomer(orderId);
            }
        }
    }

    private void sendEmailToCustomer(String orderId) {
        String customerEmail = itemsViewDao.getCustomerEmailByOrderId(orderId);
        String subject = "Order Completed";
        String body = "Dear Customer,\nYour order with ID " + orderId + " has been completed successfully.";
        mailSender.send(customerEmail, subject, body);
    }

    @Override
    public boolean isItemPendingForMoreThan10Days(String itemId) {
        String orderDateStr = itemsViewDao.getOrderDateByItemId(itemId);

        if (orderDateStr != null) {
            //format "yyyy-MM-dd"
            LocalDate orderDate = LocalDate.parse(orderDateStr);
//            System.out.println(orderDate);
            LocalDate currentDate = LocalDate.now();

            long daysBetween = ChronoUnit.DAYS.between(orderDate, currentDate);

            return daysBetween > 10;
        }

        return false;
    }

    @Override
    public boolean savePart(PartDto partDto){
         if (partDao.savePart(partDto)){
             return ordersViewDao.updateOrder(new OrdersEntity(
                     partDto.getOrderId(),
                     null,
                     partDto.getPrice() * partDto.getQuantity()
             ));
         }
         return false;
    }
}
