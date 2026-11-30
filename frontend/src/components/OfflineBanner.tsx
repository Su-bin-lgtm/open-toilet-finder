import { StyleSheet, Text, View } from 'react-native';
import { useOnlineStatus } from '../hooks/useOnlineStatus';
import { colors, spacing } from '../theme';

/** 인터넷 연결이 끊기면 화면 위쪽에 안내를 띄운다. (UI-10 인터넷 끊김) */
export default function OfflineBanner() {
  const online = useOnlineStatus();
  if (online) return null;
  return (
    <View style={styles.bar} accessibilityRole="alert">
      <Text style={styles.text}>
        인터넷 연결이 끊겼어요. 연결되면 자동으로 다시 불러와요. (지도와 새 정보는 연결이 필요해요)
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  bar: { backgroundColor: colors.orangeSoft, paddingVertical: spacing.sm, paddingHorizontal: spacing.lg },
  text: { fontSize: 13, color: colors.orange, textAlign: 'center', lineHeight: 19 },
});
