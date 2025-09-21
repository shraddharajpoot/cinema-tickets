package uk.gov.dwp.uc.pairtest;

import uk.gov.dwp.uc.pairtest.TicketService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;


public class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */

	private TicketPaymentService ticketPaymentService;
	private SeatReservationService seatReservationService;
	
	public TicketServiceImpl(TicketPaymentService ticketPaymentService, SeatReservationService seatReservationService) {
		this.ticketPaymentService = ticketPaymentService;
		this.seatReservationService = seatReservationService;
	}
	
    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {
        //if accountId <= 0 or null request, account invalid exception
    	if(accountId <= 0 || ticketTypeRequests == null) {
    		throw new InvalidPurchaseException();
    	}
    	
        int amount = 0;
        int totalSeatsToReserve = 0;
        int totalTickets = 0;
        boolean isAdultInBooking = false;

        for(TicketTypeRequest ticketTypeRequest : ticketTypeRequests){
        	if(isBookingRequestValid(ticketTypeRequest)) {
                if(ticketTypeRequest.getTicketType() == TicketTypeRequest.Type.ADULT){
                    isAdultInBooking = true;
                }
                if(ticketTypeRequest.getTicketType() != TicketTypeRequest.Type.INFANT) {
                	totalSeatsToReserve += ticketTypeRequest.getNoOfTickets();
                }
                amount += getTicketsPrice(ticketTypeRequest);
                totalTickets += ticketTypeRequest.getNoOfTickets();
        	}
        }
        
        //final booking validation
        validateFinalBooking(isAdultInBooking, totalTickets);
        
        ticketPaymentService.makePayment(accountId, amount);

        seatReservationService.reserveSeat(accountId, totalSeatsToReserve);

    }
    
    //get total tickets price for each ticketTypeRequest
    private int getTicketsPrice(TicketTypeRequest ticketTypeRequest) {
    	int perTicketPrice = switch(ticketTypeRequest.getTicketType()) {
    		case ADULT -> 25;
    		case CHILD -> 15;
    		case INFANT -> 0;
    	};    
    	return perTicketPrice * ticketTypeRequest.getNoOfTickets();
    }
    
    //validate request not null, type not null, no of tickets greater than 0
    private boolean isBookingRequestValid(TicketTypeRequest ticketTypeRequest) throws InvalidPurchaseException {
    	return ticketTypeRequest != null && ticketTypeRequest.getTicketType() != null 
    			&& ticketTypeRequest.getNoOfTickets() > 0;
    }
    
    //validate final booking is adult booking and totalTickets not greater than 25
    private void validateFinalBooking(boolean isAdultBooking, int totalTickets) throws InvalidPurchaseException {
    	if(!isAdultBooking || totalTickets > 25) {
    		throw new InvalidPurchaseException();
    	}
    }

}
