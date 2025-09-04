package org.craftedsw.tripservicekata.trip;

import org.craftedsw.tripservicekata.exception.UserNotLoggedInException;
import org.craftedsw.tripservicekata.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TripServiceTest {

    private static final User GUEST_USER = null;
    private static final User REGISTERED_USER = new User();
    private static final User ANOTHER_USER = new User();
    private static final Trip TO_BRAZIL = new Trip();
    private static final Trip TO_LONDON = new Trip();

    private TripServiceTestable tripService;

    @BeforeEach
    public void setUp() {
        tripService = new TripServiceTestable();
    }

    @Test
    public void should_throwException_whenUserIsNotLoggedIn() {
        // Arrange
        tripService.setLoggedInUser(GUEST_USER); // Simulando ninguém logado

        // Act & Assert
        assertThrows(UserNotLoggedInException.class, () -> {
            tripService.getTripsByUser(new User(), GUEST_USER);
        });
    }

    @Test
    public void should_notReturnTrips_whenUsersAreNotFriends() {
        // Arrange
        User targetUser = new User();
        targetUser.addTrip(TO_BRAZIL);
        targetUser.addFriend(ANOTHER_USER);

        tripService.setLoggedInUser(REGISTERED_USER); // Simulando um usuário logado

        // Act
        List<Trip> trips = tripService.getTripsByUser(targetUser, REGISTERED_USER);

        // Assert
        assertTrue(trips.isEmpty());
    }

    @Test
    public void should_returnTrips_whenUsersAreFriends() {
        // Arrange
        User targetUser = new User();
        targetUser.addFriend(REGISTERED_USER); // O usuário alvo é amigo do usuário logado

        tripService.setLoggedInUser(REGISTERED_USER); // Simulando o usuário logado
        tripService.addTripForUser(TO_BRAZIL);     // Simulando o retorno do DAO
        tripService.addTripForUser(TO_LONDON);

        // Act
        List<Trip> trips = tripService.getTripsByUser(targetUser, REGISTERED_USER);

        // Assert
        assertFalse(trips.isEmpty());
        assertEquals(2, trips.size());
    }

    // Classe "fake" que estende TripService para nos dar controle sobre os métodos problemáticos.
    class TripServiceTestable extends TripService {

        private User loggedInUser;
        private final List<Trip> trips = new ArrayList<>();

        @Override
        protected User getLoggedUser() {
            return loggedInUser;
        }

        @Override
        protected List<Trip> findTripsByUser(User user) {
            return trips;
        }

        void setLoggedInUser(User user) {
            this.loggedInUser = user;
        }

        void addTripForUser(Trip trip) {
            this.trips.add(trip);
        }
    }
}