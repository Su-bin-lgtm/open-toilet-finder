// 빈 데이터 상태 표시 컴포넌트 (FE-15)
import { StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { colors, radius, spacing } from '../theme';

interface EmptyViewProps {
  /** 제목 메시지 */
  title: string;
  /** 설명 메시지 */
  message: string;
  /** 액션 버튼 표시 여부 */
  showAction?: boolean;
  /** 액션 버튼 텍스트 */
  actionText?: string;
  /** 액션 버튼 핸들러 */
  onAction?: () => void;
}

export default function EmptyView({
  title,
  message,
  showAction = false,
  actionText,
  onAction,
}: EmptyViewProps) {
  return (
    <View style={styles.container}>
      <View style={styles.iconContainer}>
        <Text style={styles.icon}>🔍</Text>
      </View>
      <Text style={styles.title}>{title}</Text>
      <Text style={styles.message}>{message}</Text>
      {showAction && actionText && onAction && (
        <View style={styles.actionContainer}>
          <Text style={styles.actionText}>{actionText}</Text>
          <TouchableOpacity onPress={onAction} accessibilityRole="button">
            <Text style={styles.actionButton}>확인</Text>
          </TouchableOpacity>
        </View>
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
    backgroundColor: colors.bgSecondary,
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
  actionContainer: {
    marginTop: spacing.xl,
    alignItems: 'center',
    gap: spacing.sm,
  },
  actionText: {
    fontSize: 12,
    color: colors.subText,
  },
  actionButton: {
    fontSize: 14,
    color: colors.primary,
    fontWeight: '600',
  },
});
