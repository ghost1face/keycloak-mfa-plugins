package netzbegruenung.keycloak.authenticator.gateway;

import java.util.regex.Pattern;

import org.jboss.logging.Logger;

public class SmsUtils {
    private static final Logger logger = Logger.getLogger(SmsUtils.class);
    private static final Pattern plusPrefixPattern = Pattern.compile("\\+");

    public static String cleanPhoneNumber(String phone_number, String countrycode) {
		/*
		 * This function tries to correct several common user errors. If there is no default country
		 * prefix, this function does not dare to touch the phone number.
		 * https://en.wikipedia.org/wiki/List_of_mobile_telephone_prefixes_by_country
		 */
		if (countrycode == null || countrycode.isEmpty()) {
			logger.infof("Clean phone number: no country code set, return %s", phone_number);
			return phone_number;
		}
		String country_number = plusPrefixPattern.matcher(countrycode).replaceFirst("");
		// convert 49 to +49
		if (phone_number.startsWith(country_number)) {
			phone_number = phone_number.replaceFirst(country_number, countrycode);
			logger.infof("Clean phone number: convert 49 to +49, set phone number to %s", phone_number);
		}
		// convert 0049 to +49
		if (phone_number.startsWith("00" + country_number)) {
			phone_number = phone_number.replaceFirst("00" + country_number, countrycode);
			logger.infof("Clean phone number: convert 0049 to +49, set phone number to %s", phone_number);
		}
		// convert +490176 to +49176
		if (phone_number.startsWith(countrycode + '0')) {
			phone_number = phone_number.replaceFirst("\\+" + country_number + '0', countrycode);
			logger.infof("Clean phone number: convert +490176 to +49176, set phone number to %s", phone_number);
		}
		// convert 0 to +49
		if (phone_number.startsWith("0")) {
			phone_number = phone_number.replaceFirst("0", countrycode);
			logger.infof("Clean phone number: convert 0 to +49, set phone number to %s", phone_number);
		}
		return phone_number;
	}

    public static boolean isShortCode(String phone_number) {
        // Short codes are usually 3-6 digits long and do not start with a plus sign
        boolean isShortCode = phone_number != null && phone_number.matches("^[0-9]{3,6}$");
        logger.infof("Check if phone number %s is a short code: %b", phone_number, isShortCode);
        return isShortCode;
    }
}