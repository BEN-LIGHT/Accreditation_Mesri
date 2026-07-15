package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Notification notification = new Notification();
        notification.setIdNotification(1L);

        assertThat(notification.equals(notification)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Notification notification = new Notification();
        notification.setIdNotification(1L);

        assertThat(notification.equals(null)).isFalse();
        assertThat(notification.equals("not a Notification")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Notification notification1 = new Notification();
        notification1.setIdNotification(10L);
        Notification notification2 = new Notification();
        notification2.setIdNotification(10L);

        assertThat(notification1).isEqualTo(notification2);
        assertThat(notification2).isEqualTo(notification1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Notification notification1 = new Notification();
        notification1.setIdNotification(10L);
        Notification notification2 = new Notification();
        notification2.setIdNotification(20L);

        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Notification notification1 = new Notification();
        Notification notification2 = new Notification();
        notification2.setIdNotification(5L);

        assertThat(notification1.equals(notification2)).isFalse();
        assertThat(notification1.equals(new Notification())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Notification notification1 = new Notification();
        notification1.setIdNotification(1L);
        Notification notification2 = new Notification();
        notification2.setIdNotification(2L);

        assertThat(notification1.hashCode()).isEqualTo(notification2.hashCode());
        assertThat(notification1.hashCode()).isEqualTo(Notification.class.hashCode());
    }
}
