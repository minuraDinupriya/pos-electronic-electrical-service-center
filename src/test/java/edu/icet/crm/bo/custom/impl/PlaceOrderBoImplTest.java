package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.dao.custom.PlaceOrderDao;
import edu.icet.crm.dto.PlaceOrderDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlaceOrderBoImplTest {
    private final TestPlaceOrderDao dao = new TestPlaceOrderDao();
    private final PlaceOrderBoImpl placeOrder = new PlaceOrderBoImpl(dao);

    @Test
    void startsIdsAtOneWhenNoOrdersExist() {
        assertEquals("ord1", placeOrder.getLastOrderId());
        assertEquals("cus1", placeOrder.getLastCustomerId());
        assertEquals(0, placeOrder.getLstItemId());
    }

    @Test
    void usesTheNumericSuffixFromStoredIds() {
        dao.lastOrderId = "ord10";
        dao.lastCustomerId = "cus109";
        dao.lastItemId = "itm99";

        assertEquals("ord11", placeOrder.getLastOrderId());
        assertEquals("cus110", placeOrder.getLastCustomerId());
        assertEquals(99, placeOrder.getLstItemId());
    }

    @Test
    void passesSaveResultBackToTheController() {
        PlaceOrderDto draft = new PlaceOrderDto("cus1", "Customer", "customer@example.test", "0123456789",
                "ord1", "2026-11-29", "", List.of());

        assertFalse(placeOrder.save(draft));
        assertSame(draft, dao.submittedOrder);

        dao.saveResult = true;
        assertTrue(placeOrder.save(draft));
    }

    private static final class TestPlaceOrderDao implements PlaceOrderDao {
        private String lastOrderId;
        private String lastCustomerId;
        private String lastItemId;
        private PlaceOrderDto submittedOrder;
        private boolean saveResult;

        @Override
        public boolean save(PlaceOrderDto placeOrder) {
            submittedOrder = placeOrder;
            return saveResult;
        }

        @Override
        public String getLastOrderId() {
            return lastOrderId;
        }

        @Override
        public String getLastItemId() {
            return lastItemId;
        }

        @Override
        public String getLastCustomerId() {
            return lastCustomerId;
        }
    }
}
