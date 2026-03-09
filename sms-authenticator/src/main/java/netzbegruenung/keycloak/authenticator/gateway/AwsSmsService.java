/*
 * Copyright 2016 Red Hat, Inc. and/or its affiliates
 * and other contributors as indicated by the @author tags.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * @author Niko Köbler, https://www.n-k.de, @dasniko
 * @author Netzbegruenung e.V.
 * @author verdigado eG
 * @author Daniel Destouche @ghost1face
 */

package netzbegruenung.keycloak.authenticator.gateway;

import java.util.Map;
import org.jboss.logging.Logger;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

import java.util.HashMap;

public class AwsSmsService implements SmsService{

	private static final Logger logger = Logger.getLogger(AwsSmsService.class);

	// private final String apiurl;
	// private final Boolean urlencode;

	// private final Boolean apiTokenInHeader;
	private final String apitoken;
	private final String apiuser;
    private final String topicRegion;

	private final String senderId;
	private final String countrycode;

	// private final String apitokenattribute;
	// private final String messageattribute;
	// private final String receiverattribute;
	// private final String receiverJsonTemplate;
	// private final String senderattribute;
	// private final Boolean useUuid;
	// private final String uuidAttribute;

	// private final String jsonTemplate;

	// private final boolean hideResponsePayload;

	AwsSmsService(Map<String, String> config) {
		// apiurl = config.get("apiurl");
		// urlencode = Boolean.parseBoolean(config.getOrDefault("urlencode", "false"));

		// apiTokenInHeader = Boolean.parseBoolean(config.getOrDefault("apiTokenInHeader", "false"));
		apitoken = config.getOrDefault("apitoken", "");
		apiuser = config.getOrDefault("apiuser", "");
        topicRegion = config.getOrDefault("topicregion", Region.US_EAST_1.id());

		countrycode = config.getOrDefault("countrycode", "");
		senderId = config.get("senderId");

		// apitokenattribute = config.getOrDefault("apitokenattribute", "");
		// messageattribute = config.get("messageattribute");
		// receiverattribute = config.get("receiverattribute");
		// receiverJsonTemplate = config.getOrDefault("receiverJsonTemplate", "\"%s\"");
		// senderattribute = config.get("senderattribute");
		// useUuid = Boolean.parseBoolean(config.getOrDefault("useUuid", "false"));
		// uuidAttribute = config.getOrDefault("uuidAttribute", "");

		// jsonTemplate = config.getOrDefault("jsonTemplate", "");

		// hideResponsePayload = Boolean.parseBoolean(config.get("hideResponsePayload"));
	}

	public void send(String phoneNumber, String message) {
		phoneNumber = SmsUtils.cleanPhoneNumber(phoneNumber, countrycode);

        // TODO: consider the SnsAsyncClient
        SnsClient snsClient = SnsClient.builder()
            .region(Region.of(topicRegion))
            .credentialsProvider(() -> AwsBasicCredentials.create(apiuser, apitoken))
            .build();

        Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
        if (senderId != null && !senderId.isEmpty()) {
            if (SmsUtils.isShortCode(senderId)) {
                messageAttributes.put("AWS.MM.SMS.OriginationNumber", MessageAttributeValue.builder()
                    .stringValue(senderId)
                    .dataType("String")
                    .build());
            }
            else {
                messageAttributes.put("AWS.SNS.SMS.SenderID", MessageAttributeValue.builder()
                    .stringValue(senderId)
                    .dataType("String")
                    .build());
            }
        }

        messageAttributes.put("AWS.SNS.SMS.SMSType", MessageAttributeValue.builder()
            .stringValue("Transactional")
            .dataType("String")
            .build());

        PublishRequest publishRequest = PublishRequest.builder()
            .message(message)
            .phoneNumber(phoneNumber)
            .messageAttributes(messageAttributes)
            .build();

        logger.debugf("Sending SMS with message to phone number: %s", phoneNumber);
        PublishResponse publishResponse = snsClient.publish(publishRequest);

        logger.infof("Sent SMS to %s [MessageId: %s]", phoneNumber, publishResponse.messageId());
        logger.debugf("Full AWS SMS PublishResponse: %s", publishResponse.toString());
	}
}
