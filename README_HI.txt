EXAM SMP Chat Bridge — Paper 1.21.11

यह प्रोजेक्ट Minecraft की चैट को Discord के #mc-chat चैनल में भेजता है।
मैसेज के साथ खिलाड़ी का Minecraft head/avatar दिखाने के लिए mc-heads.net URL इस्तेमाल होता है।

महत्वपूर्ण:
- यह एक custom Paper plugin है।
- यह केवल Minecraft -> Discord भेजता है।
- Discord -> Minecraft चैट इस plugin में नहीं है।
- यह Discord Bot token नहीं मांगता; Discord Webhook URL चाहिए।
- Join/Leave messages इस plugin से नहीं भेजे जाते।
- DiscordSRV यदि Join/Leave भेज रहा है तो उसे अलग से DiscordSRV की config/messages में बंद करना होगा।
- Skin avatar के लिए खिलाड़ी की UUID से skin सेवा उपलब्ध होनी चाहिए। Offline/cracked UUID पर सही skin न भी दिखे।

SETUP:
1. Discord में #mc-chat खोलें।
2. Channel Settings -> Integrations -> Webhooks -> New Webhook।
3. Webhook का नाम "EXAM SMP" रखें और Save करें।
4. Copy Webhook URL करें। इसे किसी को न भेजें।
5. plugins/ExamSMPChatBridge/config.yml में webhook-url के अंदर URL paste करें।
6. Server restart करें।
7. Minecraft में साधारण chat message भेजकर #mc-chat देखें।

BUILD:
- JDK 21 और Gradle 8.7+ चाहिए।
- इस folder में terminal खोलकर चलाएँ:
  gradle build
- JAR यहाँ बनेगा:
  build/libs/ExamSMPChatBridge-1.0.0.jar
- JAR को server के plugins folder में upload करें और restart करें।

अगर Gradle आपके Android/hosting panel पर नहीं है:
- इस project को GitHub repository में upload करें।
- GitHub Actions workflow जोड़कर build करें (workflow file इस package में शामिल है)।
