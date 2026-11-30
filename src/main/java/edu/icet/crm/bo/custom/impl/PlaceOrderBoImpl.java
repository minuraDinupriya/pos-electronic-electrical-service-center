package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.bo.custom.PlaceOrderBo;
import edu.icet.crm.dao.DaoFactory;
import edu.icet.crm.dao.custom.PlaceOrderDao;
import edu.icet.crm.dao.util.DaoType;
import edu.icet.crm.dto.PlaceOrderDto;

public class PlaceOrderBoImpl implements PlaceOrderBo {
    private final PlaceOrderDao placeOrderDao;

    public PlaceOrderBoImpl() {
        this(DaoFactory.getInstance().getDao(DaoType.PLACE_ORDER_DAO));
    }

    PlaceOrderBoImpl(PlaceOrderDao placeOrderDao) {
        this.placeOrderDao = placeOrderDao;
    }

    @Override
    public String getLastOrderId() {
        return "ord" + (numericSuffix(placeOrderDao.getLastOrderId()) + 1);
    }

    @Override
    public int getLstItemId() {
        return numericSuffix(placeOrderDao.getLastItemId());
    }

    @Override
    public String getLastCustomerId() {
        return "cus" + (numericSuffix(placeOrderDao.getLastCustomerId()) + 1);
    }

    private int numericSuffix(String id) {
        return id == null ? 0 : Integer.parseInt(id.substring(3));
    }

    @Override
    public boolean save(PlaceOrderDto placeOrderDto) {
        return placeOrderDao.save(placeOrderDto);
    }
}
