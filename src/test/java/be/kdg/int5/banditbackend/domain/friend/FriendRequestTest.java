package be.kdg.int5.banditbackend.domain.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.*;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("FriendRequest Domain Tests")
class FriendRequestTest {

    private UserId senderId;
    private UserId receiverId;

    @BeforeEach
    void setUp() {
        senderId = new UserId(UUID.randomUUID());
        receiverId = new UserId(UUID.randomUUID());
    }

    private FriendRequest createPendingRequest() {
        return new FriendRequest(
                new FriendRequestId(UUID.randomUUID()),
                senderId,
                receiverId,
                FriendRequestStatus.PENDING,
                LocalDateTime.now(),
                null,
                RequestType.SENT
        );
    }

    @Nested
    @DisplayName("FriendRequest Creation Tests")
    class FriendRequestCreationTests {

        @Test
        @DisplayName("Should create pending friend request")
        void shouldCreatePendingFriendRequest() {
            FriendRequest request = createPendingRequest();

            assertThat(request.getSenderId()).isEqualTo(senderId);
            assertThat(request.getReceiverId()).isEqualTo(receiverId);
            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.PENDING);
            assertThat(request.getRespondedAt()).isNull();
        }

        @Test
        @DisplayName("Should create friend request without ID")
        void shouldCreateFriendRequestWithoutId() {
            FriendRequest request = new FriendRequest(
                    senderId,
                    receiverId,
                    FriendRequestStatus.PENDING,
                    LocalDateTime.now(),
                    null,
                    RequestType.FRIEND
            );

            assertThat(request.getId()).isNull();
            assertThat(request.getSenderId()).isEqualTo(senderId);
            assertThat(request.getReceiverId()).isEqualTo(receiverId);
        }

        @Test
        @DisplayName("Should default status to PENDING")
        void shouldDefaultStatusToPending() {
            FriendRequest request = new FriendRequest();
            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.PENDING);
        }
    }

    @Nested
    @DisplayName("Accept Friend Request Tests")
    class AcceptFriendRequestTests {

        @Test
        @DisplayName("Should accept pending friend request")
        void shouldAcceptPendingRequest() {
            FriendRequest request = createPendingRequest();

            request.acceptFriendRequest();

            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.ACCEPTED);
        }

        @Test
        @DisplayName("Accept should work on already accepted request (idempotent)")
        void shouldBeIdempotentOnAccept() {
            FriendRequest request = createPendingRequest();
            request.acceptFriendRequest();

            request.acceptFriendRequest();

            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.ACCEPTED);
        }
    }

    @Nested
    @DisplayName("Reject Friend Request Tests")
    class RejectFriendRequestTests {

        @Test
        @DisplayName("Should reject pending friend request")
        void shouldRejectPendingRequest() {
            FriendRequest request = createPendingRequest();

            request.rejectFriendRequest();

            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.REJECTED);
        }

        @Test
        @DisplayName("Reject should work on already rejected request (idempotent)")
        void shouldBeIdempotentOnReject() {
            FriendRequest request = createPendingRequest();
            request.rejectFriendRequest();

            request.rejectFriendRequest();

            assertThat(request.getStatus()).isEqualTo(FriendRequestStatus.REJECTED);
        }
    }

    @Nested
    @DisplayName("Request Type Tests")
    class RequestTypeTests {

        @Test
        @DisplayName("Should store SENT request type")
        void shouldStoreSentRequestType() {
            FriendRequest request = new FriendRequest(
                    senderId, receiverId, FriendRequestStatus.PENDING,
                    LocalDateTime.now(), null, RequestType.SENT
            );

            assertThat(request.getRequestType()).isEqualTo(RequestType.SENT);
        }

        @Test
        @DisplayName("Should store RECEIVED request type")
        void shouldStoreReceivedRequestType() {
            FriendRequest request = new FriendRequest(
                    senderId, receiverId, FriendRequestStatus.PENDING,
                    LocalDateTime.now(), null, RequestType.RECEIVED
            );

            assertThat(request.getRequestType()).isEqualTo(RequestType.RECEIVED);
        }
    }
}
