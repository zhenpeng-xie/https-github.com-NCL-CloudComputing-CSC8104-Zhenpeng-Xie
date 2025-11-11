package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Validator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>This class provides validation methods for Booking objects.</p>
 */
@ApplicationScoped
public class BookingValidator {

    @Inject
    Validator validator;

    @Inject
    BookingRepository crud;

    /**
     * <p>Validates the given Booking object and throws validation exceptions based on the type of error.</p>
     *
     * @param booking The Booking object to be validated
     * @throws ConstraintViolationException If Bean Validation errors exist
     * @throws Exception If the taxi is already booked on the given date
     */
    void validateBooking(Booking booking) throws ConstraintViolationException, Exception {
        // Create a bean validator and check for issues.
        Set<ConstraintViolation<Booking>> violations = validator.validate(booking);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }

        // Check if the taxi is already booked on this date
        if (taxiAlreadyBooked(booking.getTaxi().getId(), booking.getBookingDate(), booking.getId())) {
            throw new Exception("This taxi is already booked on the specified date");
        }
    }

    /**
     * <p>Checks if a taxi is already booked on a specific date.</p>
     *
     * @param taxiId The id of the taxi
     * @param bookingDate The date to check
     * @param bookingId The booking id to exclude from the search (for updates)
     * @return boolean which is true if the taxi is already booked, and false otherwise
     */
    boolean taxiAlreadyBooked(Long taxiId, java.util.Date bookingDate, Long bookingId) {
        List<Booking> bookings = null;
        try {
            bookings = crud.findByTaxi(taxiId);
        } catch (NoResultException e) {
            // ignore
        }

        if (bookings != null) {
            // Normalize the input date to remove time component
            java.util.Calendar inputCal = java.util.Calendar.getInstance();
            inputCal.setTime(bookingDate);
            inputCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            inputCal.set(java.util.Calendar.MINUTE, 0);
            inputCal.set(java.util.Calendar.SECOND, 0);
            inputCal.set(java.util.Calendar.MILLISECOND, 0);

            for (Booking booking : bookings) {
                // Skip the current booking if we're updating
                if (bookingId != null && booking.getId().equals(bookingId)) {
                    continue;
                }

                // Normalize the booking date to remove time component
                java.util.Calendar bookingCal = java.util.Calendar.getInstance();
                bookingCal.setTime(booking.getBookingDate());
                bookingCal.set(java.util.Calendar.HOUR_OF_DAY, 0);
                bookingCal.set(java.util.Calendar.MINUTE, 0);
                bookingCal.set(java.util.Calendar.SECOND, 0);
                bookingCal.set(java.util.Calendar.MILLISECOND, 0);

                // Check if the dates match (date only, no time)
                if (inputCal.equals(bookingCal)) {
                    return true;
                }
            }
        }
        return false;
    }
}
