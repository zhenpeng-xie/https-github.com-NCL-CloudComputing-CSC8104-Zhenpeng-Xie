package uk.ac.newcastle.enterprisemiddleware.taxi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import uk.ac.newcastle.enterprisemiddleware.booking.Booking;

import javax.persistence.*;
import javax.validation.constraints.*;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>This is the Taxi Domain object. The Taxi class represents how taxi resources are represented in the
 * application database.</p>
 *
 * <p>The class also specifies how taxis are retrieved from the database (with @NamedQueries), and acceptable values
 * for Taxi fields (with @NotNull, @Pattern etc...)</p>
 */
@Entity
@NamedQueries({
        @NamedQuery(name = Taxi.FIND_ALL, query = "SELECT t FROM Taxi t ORDER BY t.registrationNumber ASC"),
        @NamedQuery(name = Taxi.FIND_BY_REGISTRATION, query = "SELECT t FROM Taxi t WHERE t.registrationNumber = :registrationNumber")
})
@XmlRootElement
@Table(name = "taxi", uniqueConstraints = @UniqueConstraint(columnNames = "registration_number"))
public class Taxi implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String FIND_ALL = "Taxi.findAll";
    public static final String FIND_BY_REGISTRATION = "Taxi.findByRegistration";

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;

    @NotNull
    @Pattern(regexp = "^[A-Z]{1}[0-9]{4}$", message = "Registration number must start with one uppercase letter followed by 4 digits")
    @Column(name = "registration_number")
    private String registrationNumber;

    @NotNull
    @Min(value = 2, message = "Number of seats must be at least 2")
    @Column(name = "seat_count")
    private Integer seatCount;

    @JsonIgnore
    @OneToMany(mappedBy = "taxi", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Booking> bookings = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public Integer getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(Integer seatCount) {
        this.seatCount = seatCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Taxi)) return false;
        Taxi taxi = (Taxi) o;
        return registrationNumber.equals(taxi.registrationNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(registrationNumber);
    }

    @Override
    public String toString() {
        return "Taxi{" +
                "id=" + id +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", seatCount=" + seatCount +
                '}';
    }
}
