//package com.jobportal.util;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//import java.util.Set;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//
//import com.jobportal.exception.BusinessRuleException;
//
//class PageRequestsTests {
//
//    private static final Set<String> ALLOWED = Set.of("createdAt", "title");
//
//    @Test
//    void shouldBuildPageableWithTieBreaker() {
//        Pageable pageable = PageRequests.of(2, 10, "title", "asc", ALLOWED);
//
//        assertEquals(2, pageable.getPageNumber());
//        assertEquals(10, pageable.getPageSize());
//        assertEquals(Sort.Direction.ASC, pageable.getSort().getOrderFor("title").getDirection());
//        assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("id").getDirection());
//    }
//
//    @Test
//    void shouldRejectNegativePage() {
//        assertThrows(BusinessRuleException.class, () -> PageRequests.of(-1, 10, "title", "asc", ALLOWED));
//    }
//
//    @Test
//    void shouldRejectOversizedOrZeroPageSize() {
//        assertThrows(BusinessRuleException.class, () -> PageRequests.of(0, 51, "title", "asc", ALLOWED));
//        assertThrows(BusinessRuleException.class, () -> PageRequests.of(0, 0, "title", "asc", ALLOWED));
//    }
//
//    @Test
//    void shouldRejectSortFieldOutsideWhitelist() {
//        assertThrows(BusinessRuleException.class,
//                () -> PageRequests.of(0, 10, "postedBy.password", "asc", ALLOWED));
//    }
//
//    @Test
//    void shouldRejectUnknownDirection() {
//        assertThrows(BusinessRuleException.class, () -> PageRequests.of(0, 10, "title", "up", ALLOWED));
//    }
//}