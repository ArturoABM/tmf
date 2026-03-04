package mx.att.digital.api.tmf632.models.util;

import mx.att.digital.api.tmf632.models.*;
import java.util.Collection;
import java.util.Optional;

/**
 * ModelUtil to transforms
 */
public class ModelUtil {

    /**
     * Build user scim 2 user scim 2.
     *
     * @param individual the individual
     * @param userSCIM2  the userSCIM2
     * @return UserSCIM2 user scim 2
     */
    public UserSCIM2 buildUserSCIM2(IndividualNewDomain individual, UserSCIM2 userSCIM2) {
        setNames(individual, userSCIM2);
        setContacts(individual.getContactMedium(), userSCIM2);
        setPhoto(individual.getPartyCharacteristic(), userSCIM2);
        setPassword(individual.getPartyCharacteristic(), userSCIM2);
        userSCIM2.setIsAdmin("true");
        return userSCIM2;
    }

    /** 
     * @param ind the ind
     * @param user the user
     */
    private void setNames(IndividualNewDomain ind, UserSCIM2 user) {
        Optional.ofNullable(ind.getGivenName())
                .ifPresent(user::setFirstName);
        Optional.ofNullable(ind.getFamilyName())
                .ifPresent(user::setLastName);
    }

    /** 
     * @param contacts the contacts
     * @param user the user
     */
    private void setContacts(Collection<ContactMediumDomain> contacts, UserSCIM2 user) {
        if (contacts == null) return;
        contacts.stream()
                .filter(cm -> "PhoneContactMedium".equals(cm.getType()))
                .findFirst()
                .map(ContactMediumDomain::getPhoneNumber)
                .ifPresent(user::setPhone);

        contacts.stream()
                .filter(cm -> "EmailContactMedium".equals(cm.getType()))
                .findFirst()
                .map(ContactMediumDomain::getEmailAddress)
                .ifPresent(user::setEmail);
    }

    /** 
     * @param chars the characteristics
     * @param user the user
     */
    private void setPhoto(Collection<AbstractCharacteristicDomain> chars, UserSCIM2 user) {
        if (chars == null) return;
        chars.stream()
             .filter(ch -> "avatarPicture".equals(ch.getName()))
             .findFirst()
             .filter(StringCharacteristicDomain.class::isInstance)
             .map(StringCharacteristicDomain.class::cast)
             .map(StringCharacteristicDomain::getValue)
             .ifPresent(user::setUrlPhoto);
    }

    /** 
     * @param chars the characteristics
     * @param user the user
     */
    private void setPassword(Collection<AbstractCharacteristicDomain> chars, UserSCIM2 user) {
        if (chars == null) return;
        chars.stream()
             .filter(ch -> "password".equals(ch.getName()))
             .findFirst()
             .filter(StringCharacteristicDomain.class::isInstance)
             .map(StringCharacteristicDomain.class::cast)
             .map(StringCharacteristicDomain::getValue)
             .ifPresent(user::setPassword);
    }
}