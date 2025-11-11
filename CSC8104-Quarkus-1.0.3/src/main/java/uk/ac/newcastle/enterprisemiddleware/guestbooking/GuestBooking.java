package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;

import java.io.Serializable;

/**
 * <p>This is a simple POJO (not a JPA Entity) used to accept JSON data for creating both a Customer and a Booking
 * in a single transaction.</p>
 *
 * <p>This class is not persisted to the database. It only serves as a data transfer object.</p>
 */
public class GuestBooking implements Serializable {
    private static final long serialVersionUID = 1L;

    private Customer customer;
    private Booking booking;

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    @Override
    public String toString() {
        return "GuestBooking{" +
                "customer=" + customer +
                ", booking=" + booking +
                '}';
    }
}
