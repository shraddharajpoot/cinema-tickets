package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.TicketServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;

public class TicketServiceImplTest {
	private TicketServiceImpl ticketServiceImpl;
	private TicketPaymentService ticketPaymentServiceMock;
	private SeatReservationService seatReservationServiceMock;
	
	@BeforeEach
	void setService() {
		ticketPaymentServiceMock = mock(TicketPaymentService.class);
		seatReservationServiceMock = mock(SeatReservationService.class);
		ticketServiceImpl = new TicketServiceImpl(ticketPaymentServiceMock, seatReservationServiceMock);
	}
	
	@Test
	void purchaseTickets_validAllTypeBooking() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3)};
		assertDoesNotThrow(() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
		
	}
	
	@Test
	void purchaseTickets_invalidNoAdultBooking() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3)};
		assertThrows( InvalidPurchaseException.class, 
												() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
	
	@Test
	void purchaseTickets_invalidMaxBooking() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 15),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 10),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 10)};
		assertThrows( InvalidPurchaseException.class, 
												() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
	@Test
	void purchaseTickets_invalidAccountId() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2)};
		assertThrows( InvalidPurchaseException.class, 
												() -> ticketServiceImpl.purchaseTickets(0L, bookingRequest));
	}
	
	@Test
	void purchaseTickets_validateAmount() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2)};
		
		ArgumentCaptor<Integer> capturedPrice = ArgumentCaptor.forClass(Integer.class);

		ticketServiceImpl.purchaseTickets(1000L, bookingRequest); 
		verify(ticketPaymentServiceMock).makePayment(eq(1000L), capturedPrice.capture());
		
		int price = capturedPrice.getValue();
		assertEquals(155, price);
	}
	
	@Test
	void purchaseTickets_validateNoOfReserveSeats() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2)};
		ArgumentCaptor<Integer> capturedNoOfReserveSeats = ArgumentCaptor.forClass(Integer.class);

		ticketServiceImpl.purchaseTickets(1000L, bookingRequest); 
		verify(seatReservationServiceMock).reserveSeat(eq(1000L), capturedNoOfReserveSeats.capture());
		
		int noOfReserveSeats = capturedNoOfReserveSeats.getValue();
		assertEquals(7, noOfReserveSeats);
	}
	
	@Test
	void purchaseTickets_invalidNullInRequest() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 15),
				null,
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3)};
		assertDoesNotThrow(() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
	
	@Test
	void purchaseTickets_invalidNoOfTickets() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3)};
		assertThrows( InvalidPurchaseException.class, 
				() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
	
	@Test
	void purchaseTickets_validNoOfTicketsWithZeroChild() {
		TicketTypeRequest[] bookingRequest = {
				new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5),
				new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 0),
				new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2)};
		ArgumentCaptor<Integer> capturedNoOfReserveTickets = ArgumentCaptor.forClass(Integer.class);

		ticketServiceImpl.purchaseTickets(1000L, bookingRequest); 
		verify(seatReservationServiceMock).reserveSeat(eq(1000L), capturedNoOfReserveTickets.capture());
		
		int noOfReserveTickets = capturedNoOfReserveTickets.getValue();
		assertEquals(5, noOfReserveTickets);
	}
	
	@Test
	void purchaseTickets_validateEmptyRequest() {
		TicketTypeRequest[] bookingRequest = {};
		assertThrows( InvalidPurchaseException.class, 
				() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
	
	@Test
	void purchaseTickets_validateNullRequest() {
		TicketTypeRequest[] bookingRequest = null;
		assertThrows( InvalidPurchaseException.class, 
				() -> ticketServiceImpl.purchaseTickets(1000L, bookingRequest));
	}
}
