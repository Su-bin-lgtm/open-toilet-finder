// 오류 상태 표시 컴포넌트 (FE-15)
import { StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { colors, radius, spacing } from '../theme';

interface ErrorViewProps {
  /** 오류 메시지 */
  message: string;
  /** 재시도 버튼 표시 여부 (기본: true) */
  showRetry?: boolean;
  /** 재시도 핸들러 */
  onRetry?: () => void;
  /** 작은 오류 표시 (인라인) */
  small?: boolean;
}

export default function ErrorView({
  message,
  showRetry = true,
  onRetry,
  small = false,
}: ErrorViewProps) {
  if (small) {
    return (
      <View style={styles.smallContainer}>
        <Text style={styles.smallIcon}>⚠️</Text>
        <Text style={styles.smallMessage}>{message}</Text>
        {showRetry && onRetry && (
          <TouchableOpacity onPress={onRetry} accessibilityRole="button">
            <Text style={styles.smallRetry}>재시도</Text>
          </TouchableOpacity>
        )}
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.iconContainer}>
        <Text style={styles.icon}>⚠️</Text>
      </View>
      <Text style={styles.title}>문제가 발생했어요</Text>
      <Text style={styles.message}>{message}</Text>
      {showRetry && onRetry && (
        <TouchableOpacity
          style={styles.retryButton}
          onPress={onRetry}
          accessibilityRole="button"
        >
          <Text style={styles.retryButtonText}>다시 시도하기</Text>
        </TouchableOpacity>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: spacing.xl,
    gap: spacing.md,
  },
  iconContainer: {
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: colors.errorBg,
    alignItems: 'center',
    justifyContent: 'center',
  },
  icon: {
    fontSize: 40,
  },
  title: {
    fontSize: 18,
    fontWeight: '600',
    color: colors.text,
    textAlign: 'center',
  },
  message: {
    fontSize: 14,
    color: colors.subText,
    textAlign: 'center',
    marginTop: spacing.sm,
  },
  retryButton: {
    marginTop: spacing.xl,
    paddingHorizontal: spacing.xl,
    paddingVertical: spacing.md,
    backgroundColor: colors.primary,
    borderRadius: radius.md,
  },
  retryButtonText: {
    color: colors.white,
    fontSize: 16,
    fontWeight: '600',
  },
  smallContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: spacing.sm,
    padding: spacing.sm,
    backgroundColor: colors.errorBg,
    borderRadius: radius.sm,
  },
  smallIcon: {
    fontSize: 16,
  },
  smallMessage: {
    flex: 1,
    fontSize: 12,
    color: colors.error,
  },
  smallRetry: {
    fontSize: 12,
    color: colors.primary,
    fontWeight: '600',
  },
});
