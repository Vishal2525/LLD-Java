import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Notification system from first principles. JDK 17 or later.
 * Run all stages with    java NotificationStepByStep.java
 * Run a single stage     java NotificationStepByStep.java 6
 *
 * Start with main(). Pick one stage, then read its run() method.
 * Each static class groups code in this one file. Stage1.NotificationService
 * and Stage2.NotificationService are separate versions of the same idea.
 * The example phone number and email are just strings printed on your screen.
 * Stages 4-7 reuse the channel classes introduced earlier in this file.
 * All delivery is simulated. The last stage includes 12 executable checks.
 */
public class NotificationStepByStep {
    static final String EMAIL = "shivendra@example.com";
    static final String PHONE = "9876543210";
    static final String TOKEN = "device-7";
    static final String ORDER = "Order confirmed";

    public static void main(String[] args) {
        String stage = "all";
        if (args.length == 1) {
            stage = args[0];
        }

        if (args.length > 1 || (!stage.equals("all") && !stage.matches("[1-9]"))) {
            System.out.println("Choose a stage from 1 to 9, or run without arguments.");
            return;
        }

        if (stage.equals("all") || stage.equals("1")) {
            Stage1.run();
        }
        if (stage.equals("all") || stage.equals("2")) {
            Stage2.run();
        }
        if (stage.equals("all") || stage.equals("3")) {
            Stage3.run();
        }
        if (stage.equals("all") || stage.equals("4")) {
            Stage4.run();
        }
        if (stage.equals("all") || stage.equals("5")) {
            Stage5.run();
        }
        if (stage.equals("all") || stage.equals("6")) {
            Stage6.run();
        }
        if (stage.equals("all") || stage.equals("7")) {
            Stage7.run();
        }
        if (stage.equals("all") || stage.equals("8")) {
            Stage8.run();
        }
        if (stage.equals("all") || stage.equals("9")) {
            Stage9.run();
        }
    }

    // 1. What is the smallest solution when we only send email?
    static class Stage1 {
        static class NotificationService {
            void send(String to, String text) {
                System.out.println("Email to " + to + " | " + text);
            }
        }
        static void run() {
            System.out.println("\n1. Email only");
            NotificationService service = new NotificationService();
            service.send(EMAIL, ORDER);
        }
    }

    // 2. Brute force. Every new channel adds another responsibility here.
    static class Stage2 {
        enum Channel { EMAIL, SMS, PUSH }

        static class NotificationService {
            void send(Channel channel, String to, String text) {
                if (channel == Channel.EMAIL) {
                    System.out.println("Email to " + to + " | " + text);
                } else if (channel == Channel.SMS) {
                    System.out.println("SMS to " + to + " | " + text);
                } else if (channel == Channel.PUSH) {
                    System.out.println("Push to " + to + " | " + text);
                } else {
                    throw new IllegalArgumentException("Missing channel");
                }
            }
        }
        static void run() {
            System.out.println("\n2. Brute force with if-else");
            NotificationService service = new NotificationService();
            service.send(Channel.EMAIL, EMAIL, ORDER);
            service.send(Channel.SMS, PHONE, ORDER);
            service.send(Channel.PUSH, TOKEN, ORDER);
        }
    }

    // 3. Can each channel own its sending logic? The common method is send().
    interface NotificationChannel {
        void send(String to, String text);
    }
    static class EmailChannel implements NotificationChannel {
        @Override
        public void send(String to, String text) {
            System.out.println("Email to " + to + " | " + text);
        }
    }
    static class SmsChannel implements NotificationChannel {
        @Override
        public void send(String to, String text) {
            System.out.println("SMS to " + to + " | " + text);
        }
    }
    static class PushChannel implements NotificationChannel {
        @Override
        public void send(String to, String text) {
            System.out.println("Push to " + to + " | " + text);
        }
    }
    static class Stage3 {
        static class NotificationService {
            // Still coupled to email. Switching to SMS requires editing this class.
            private final EmailChannel channel = new EmailChannel();
            void send(String to, String text) {
                channel.send(to, text);
            }
        }
        static void run() {
            System.out.println("\n3. Separate classes with a hardcoded dependency");
            NotificationService service = new NotificationService();
            service.send(EMAIL, ORDER);
        }
    }

    // 4. Who should choose the implementation? Let the caller inject a strategy.
    static class NotificationService {
        private final NotificationChannel channel;

        NotificationService(NotificationChannel channel) {
            // Both references point to the same channel object.
            this.channel = channel;
        }
        void send(String to, String text) {
            channel.send(to, text);
        }
    }
    static class Stage4 {
        static void run() {
            System.out.println("\n4. Strategy and constructor injection");
            NotificationChannel channel = new SmsChannel();
            NotificationService service = new NotificationService(channel);
            service.send(PHONE, ORDER);

            NotificationChannel push = new PushChannel();
            NotificationService pushService = new NotificationService(push);
            pushService.send(TOKEN, ORDER);
        }
    }

    // 5. The client receives a string. Centralize the mapping for all controllers.
    static class Stage5 {
        static class NotificationFactory {
            static NotificationChannel create(String type) {
                if ("EMAIL".equals(type)) {
                    return new EmailChannel();
                }
                if ("SMS".equals(type)) {
                    return new SmsChannel();
                }
                if ("PUSH".equals(type)) {
                    return new PushChannel();
                }
                throw new IllegalArgumentException("Unknown channel " + type);
            }
        }
        static void run() {
            System.out.println("\n5. Simple Factory");
            NotificationChannel sms = NotificationFactory.create("SMS");
            NotificationService service = new NotificationService(sms);
            service.send(PHONE, ORDER);
            try {
                NotificationFactory.create("WHATSAPP");
                throw new AssertionError("Stage 5 should reject WhatsApp");
            } catch (IllegalArgumentException expected) {
                System.out.println("Expected failure before extension: " + expected.getMessage());
            }
        }
    }

    // 6. What two edits enable WhatsApp? Implement the contract and map its name.
    static class WhatsAppChannel implements NotificationChannel {
        @Override
        public void send(String to, String text) {
            System.out.println("WhatsApp to " + to + " | " + text);
        }
    }
    static class Stage6 {
        static class NotificationFactory {
            static NotificationChannel create(String type) {
                if ("WHATSAPP".equals(type)) {
                    return new WhatsAppChannel();
                }
                if ("EMAIL".equals(type)) {
                    return new EmailChannel();
                }
                if ("SMS".equals(type)) {
                    return new SmsChannel();
                }
                if ("PUSH".equals(type)) {
                    return new PushChannel();
                }
                throw new IllegalArgumentException("Unknown channel " + type);
            }
        }
        static void run() {
            System.out.println("\n6. Add WhatsApp");
            NotificationChannel channel = NotificationFactory.create("WHATSAPP");
            NotificationService service = new NotificationService(channel);
            service.send(PHONE, ORDER);
        }
    }

    // 7. Why create a fresh object every time?
    // Our channels keep no customer data. We can safely reuse one of each.
    // A Map is a lookup table. The key "SMS" points to an SmsChannel object.
    static class Stage7 {
        static class ChannelRegistry {
            private final Map<String, NotificationChannel> channels = new HashMap<>();

            ChannelRegistry() {
                channels.put("EMAIL", new EmailChannel());
                channels.put("SMS", new SmsChannel());
                channels.put("PUSH", new PushChannel());
                channels.put("WHATSAPP", new WhatsAppChannel());
            }

            NotificationChannel find(String name) {
                String key = normalize(name);
                NotificationChannel channel = channels.get(key);
                if (channel == null) {
                    throw new IllegalArgumentException("Unknown channel " + name);
                }
                return channel;
            }
        }

        static void run() {
            System.out.println("\n7. Look up an existing channel");
            ChannelRegistry registry = new ChannelRegistry();
            NotificationChannel sms = registry.find(" sms ");
            NotificationService service = new NotificationService(sms);
            service.send(PHONE, ORDER);

            NotificationChannel secondLookup = registry.find("SMS");
            // For objects, == asks whether both variables point to the same object.
            System.out.println("Same SMS object reused? " + (sms == secondLookup));
        }
    }

    // " sms " and "SMS" should select the same channel.
    static String normalize(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enter a channel name");
        }
        return name.trim().toUpperCase(Locale.ROOT);
    }

    // 8. Who accepted the message? Who can report its status?
    // Each simulated provider owns a separate set of messages.
    // Both providers start numbering their messages at 101.
    static class Stage8 {
        static void run() {
            System.out.println("\n8. Choose a sender and tracker together");
            AwsFactory aws = new AwsFactory();
            ProviderFactory firebase = new FirebaseFactory();

            Message sms = new Message("SMS", PHONE, ORDER);
            Message push = new Message("PUSH", TOKEN, "Dispatched");

            Sender awsSender = aws.createSender();
            Sender firebaseSender = firebase.createSender();
            String awsId = awsSender.send(sms);
            firebaseSender.send(push);
            aws.markDelivered(awsId);

            // Intentional mistake. Firebase also has a message numbered 101.
            DeliveryStatusService wrongTracker = firebase.createStatusService();
            System.out.println("Wrong lookup for AWS 101 -> " + wrongTracker.getStatus(awsId));

            // Fix. Take the tracker from the same factory as the sender.
            DeliveryStatusService correctTracker = aws.createStatusService();
            System.out.println("Correct lookup for AWS 101 -> " + correctTracker.getStatus(awsId));
        }
    }

    // Bundle the three pieces of information that travel together.
    static class Message {
        final String channel;
        final String recipient;
        final String text;

        Message(String channel, String recipient, String text) {
            this.channel = channel;
            this.recipient = recipient;
            this.text = text;
        }
    }

    interface Sender {
        String send(Message message);
    }

    interface DeliveryStatusService {
        String getStatus(String messageId);
    }

    // Abstract Factory. Both products use the same provider's data.
    interface ProviderFactory {
        String getName();
        Sender createSender();
        DeliveryStatusService createStatusService();

    }

    // Shared simulation code. A real implementation would call a provider API.
    static class Mailbox {
        private final Map<String, String> statuses = new HashMap<>();
        private int nextId = 101;
        Message lastMessage;
        int sendCount = 0;

        String accept(Message message) {
            String id = String.valueOf(nextId);
            nextId++;
            lastMessage = message;
            sendCount++;
            statuses.put(id, "PENDING");
            return id;
        }

        String lookup(String id) {
            return statuses.getOrDefault(id, "UNKNOWN");
        }

        void markDelivered(String id) {
            if (!statuses.containsKey(id)) {
                throw new IllegalArgumentException("Unknown message " + id);
            }
            statuses.put(id, "DELIVERED");
        }
    }

    static class AwsSender implements Sender {
        private final Mailbox mailbox;

        AwsSender(Mailbox mailbox) {
            this.mailbox = mailbox;
        }

        @Override
        public String send(Message message) {
            System.out.println("AWS accepted " + message.channel + " for " + message.recipient);
            return mailbox.accept(message);
        }
    }

    static class AwsStatusService implements DeliveryStatusService {
        private final Mailbox mailbox;

        AwsStatusService(Mailbox mailbox) {
            this.mailbox = mailbox;
        }

        @Override
        public String getStatus(String messageId) {
            return mailbox.lookup(messageId);
        }
    }

    static class AwsFactory implements ProviderFactory {
        private final Mailbox mailbox = new Mailbox();

        @Override
        public String getName() {
            return "AWS";
        }

        @Override
        public Sender createSender() {
            return new AwsSender(mailbox);
        }

        @Override
        public DeliveryStatusService createStatusService() {
            return new AwsStatusService(mailbox);
        }

        // Test helper. Simulate a delivery update.
        void markDelivered(String id) {
            mailbox.markDelivered(id);
        }
    }

    static class FirebaseSender implements Sender {
        private final Mailbox mailbox;

        FirebaseSender(Mailbox mailbox) {
            this.mailbox = mailbox;
        }

        @Override
        public String send(Message message) {
            System.out.println("Firebase accepted " + message.channel + " for " + message.recipient);
            return mailbox.accept(message);
        }
    }

    static class FirebaseStatusService implements DeliveryStatusService {
        private final Mailbox mailbox;

        FirebaseStatusService(Mailbox mailbox) {
            this.mailbox = mailbox;
        }

        @Override
        public String getStatus(String messageId) {
            return mailbox.lookup(messageId);
        }
    }

    static class FirebaseFactory implements ProviderFactory {
        private final Mailbox mailbox = new Mailbox();

        @Override
        public String getName() {
            return "Firebase";
        }

        @Override
        public Sender createSender() {
            return new FirebaseSender(mailbox);
        }

        @Override
        public DeliveryStatusService createStatusService() {
            return new FirebaseStatusService(mailbox);
        }

        // Test helper. Simulate a delivery update.
        void markDelivered(String id) {
            mailbox.markDelivered(id);
        }
    }

    // 9. Combine the decisions. Follow run(), then read send() and track().
    // A channel prepares the message. A provider sends it exactly once per call.
    // The receipt tells us which provider to ask later.
    static class Stage9 {
        static void run() {
            System.out.println("\n9. Optimized design with delivery tracking");

            AwsFactory aws = new AwsFactory();
            FirebaseFactory firebase = new FirebaseFactory();
            NotificationService service = new NotificationService(aws, firebase);

            // Today we use AWS. A receipt means accepted, so status starts as PENDING.
            Receipt first = service.send(" sms ", PHONE, ORDER);
            check("SMS reached only AWS", aws.mailbox.sendCount == 1
                    && firebase.mailbox.sendCount == 0
                    && "SMS".equals(aws.mailbox.lastMessage.channel)
                    && PHONE.equals(aws.mailbox.lastMessage.recipient)
                    && ORDER.equals(aws.mailbox.lastMessage.text));
            check("Accepted message is pending", "PENDING".equals(service.track(first)));
            aws.markDelivered(first.messageId);

            // Tomorrow new messages go through Firebase.
            service.chooseProvider("Firebase");
            Receipt second = service.send("WHATSAPP", PHONE, "Dispatched");
            check("WhatsApp reached Firebase",
                    "WHATSAPP".equals(firebase.mailbox.lastMessage.channel));
            check("Both providers issued the same ID", first.messageId.equals(second.messageId));

            String firstStatus = service.track(first);
            String secondStatus = service.track(second);
            System.out.println(first.provider + " " + first.messageId + " -> " + firstStatus);
            System.out.println(second.provider + " " + second.messageId + " -> " + secondStatus);
            check("Each receipt finds its own status",
                    "DELIVERED".equals(firstStatus) && "PENDING".equals(secondStatus));

            service.chooseProvider("AWS");
            service.send("EMAIL", EMAIL, "Invoice");
            check("Email reached AWS", "EMAIL".equals(aws.mailbox.lastMessage.channel));

            service.chooseProvider("Firebase");
            service.send("PUSH", TOKEN, "Ready");
            check("Push reached Firebase", "PUSH".equals(firebase.mailbox.lastMessage.channel));

            expectRejection(service, "FAX", PHONE, ORDER, "Unknown channel");
            expectRejection(service, "SMS", "abc", ORDER, "Invalid phone");
            expectRejection(service, "SMS", PHONE, " ", "Blank message");
            check("Bad requests never reached either sender",
                    aws.mailbox.sendCount == 2 && firebase.mailbox.sendCount == 2);
            Receipt missing = new Receipt("AWS", "404");
            check("Missing message returns UNKNOWN", "UNKNOWN".equals(service.track(missing)));
        }

        // Save both fields together. In this demo they stay in memory.
        static class Receipt {
            final String provider;
            final String messageId;

            Receipt(String provider, String messageId) {
                this.provider = provider;
                this.messageId = messageId;
            }
        }

        static class NotificationService {
            private final ChannelRegistry channels = new ChannelRegistry();
            private final Map<String, ProviderFactory> providers = new HashMap<>();
            private ProviderFactory currentProvider;

            NotificationService(ProviderFactory first, ProviderFactory second) {
                providers.put(first.getName(), first);
                providers.put(second.getName(), second);
                currentProvider = first;
            }

            void chooseProvider(String name) {
                currentProvider = findProvider(name);
            }

            private ProviderFactory findProvider(String name) {
                ProviderFactory provider = providers.get(name);
                if (provider == null) {
                    throw new IllegalArgumentException("Unknown provider " + name);
                }
                return provider;
            }

            Receipt send(String channelName, String recipient, String text) {
                if (recipient == null || recipient.isBlank()) {
                    throw new IllegalArgumentException("Missing recipient");
                }
                if (text == null || text.isBlank()) {
                    throw new IllegalArgumentException("Blank message");
                }

                // Step 1. Choose the channel and prepare its message.
                Channel channel = channels.find(channelName);
                Message message = channel.prepare(recipient, text);

                // Step 2. Use one provider for this entire send.
                ProviderFactory provider = currentProvider;
                Sender sender = provider.createSender();
                String id = sender.send(message);

                // Step 3. Remember who accepted the message.
                return new Receipt(provider.getName(), id);
            }

            String track(Receipt receipt) {
                // A default can change. The receipt remembers the original provider.
                ProviderFactory original = findProvider(receipt.provider);
                DeliveryStatusService tracker = original.createStatusService();
                return tracker.getStatus(receipt.messageId);
            }
        }

        // Earlier channels printed the message. Now the provider performs delivery,
        // so each channel only checks its destination and builds a Message.
        interface Channel {
            Message prepare(String recipient, String text);
        }

        static class EmailChannel implements Channel {
            @Override
            public Message prepare(String recipient, String text) {
                // Deliberately simple classroom validation.
                if (!recipient.contains("@")) {
                    throw new IllegalArgumentException("Invalid email");
                }
                return new Message("EMAIL", recipient, text);
            }
        }

        static class SmsChannel implements Channel {
            @Override
            public Message prepare(String recipient, String text) {
                checkPhone(recipient);
                return new Message("SMS", recipient, text);
            }
        }

        static class WhatsAppChannel implements Channel {
            @Override
            public Message prepare(String recipient, String text) {
                checkPhone(recipient);
                return new Message("WHATSAPP", recipient, text);
            }
        }

        static class PushChannel implements Channel {
            @Override
            public Message prepare(String deviceToken, String text) {
                return new Message("PUSH", deviceToken, text);
            }
        }

        static void checkPhone(String number) {
            // Our example accepts an optional plus sign followed by 7 to 15 digits.
            if (!number.matches("[+]?[0-9]{7,15}")) {
                throw new IllegalArgumentException("Invalid phone");
            }
        }

        static class ChannelRegistry {
            private final Map<String, Channel> channels = new HashMap<>();

            ChannelRegistry() {
                channels.put("EMAIL", new EmailChannel());
                channels.put("SMS", new SmsChannel());
                channels.put("PUSH", new PushChannel());
                channels.put("WHATSAPP", new WhatsAppChannel());
            }

            Channel find(String name) {
                String key = normalize(name);
                Channel channel = channels.get(key);
                if (channel == null) {
                    throw new IllegalArgumentException("Unknown channel");
                }
                return channel;
            }
        }

        // Small test helpers. A failed check stops the program at the problem.
        static void check(String description, boolean passed) {
            if (!passed) {
                throw new AssertionError(description);
            }
            System.out.println("PASS  " + description);
        }

        static void expectRejection(NotificationService service, String channel,
                                    String recipient, String text, String expectedError) {
            try {
                service.send(channel, recipient, text);
            } catch (IllegalArgumentException error) {
                check(expectedError, expectedError.equals(error.getMessage()));
                return;
            }
            throw new AssertionError("Expected rejection for " + expectedError);
        }
    }
}
