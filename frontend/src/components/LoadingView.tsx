// 로딩 상태 표시 컴포넌트 (FE-15)
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';
import { colors, spacing } from '../theme';

interface LoadingViewProps {
  /** 로딩 메시지 (기본: "로딩 중입니다") */
  message?: string;
  /** 작은 로딩 아이콘만 표시할지 여부 (기본: false) */
  small?: boolean;
}

export default function LoadingView({ message = '로딩 중입니다', small = false }: LoadingViewProps) {
  if (small) {
    return <ActivityIndicator color={colors.primary} />;
  }

  return (
    <View style={styles.container}>
      <ActivityIndicator size="large" color={colors.primary} />
      <Text style={styles.message}>{message}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    gap: spacing.md,
  },
  message: {
    marginTop: spacing.md,
    fontSize: 14,
    color: colors.subText,
  },
});
