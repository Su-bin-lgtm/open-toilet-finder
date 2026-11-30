// 로딩 · 오류 · 빈 상태를 같은 모양으로 보여 주는 공통 화면 (UI-10, FE-15)
// 화면마다 따로 만들지 않고 이 컴포넌트를 쓰면 문구와 버튼 위치가 통일된다.
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';
import { colors, radius, spacing } from '../theme';

export type StateKind = 'loading' | 'error' | 'empty';

export interface StateAction {
  label: string;
  onPress: () => void;
  /** true 면 파란 강조 버튼 */
  primary?: boolean;
}

interface Props {
  kind: StateKind;
  title: string;
  message?: string;
  actions?: StateAction[];
  /** 목록 안처럼 좁은 곳에 넣을 때 여백을 줄인다. */
  compact?: boolean;
}

const ICON: Record<Exclude<StateKind, 'loading'>, string> = { error: '⚠️', empty: '🔎' };

export default function StateView({ kind, title, message, actions, compact = false }: Props) {
  return (
    <View
      style={[styles.box, compact && styles.compact]}
      accessibilityRole={kind === 'error' ? 'alert' : undefined}
      accessibilityLiveRegion="polite"
    >
      {kind === 'loading' ? (
        <ActivityIndicator size="large" color={colors.primary} />
      ) : (
        <Text style={styles.icon}>{ICON[kind]}</Text>
      )}
      <Text style={[styles.title, kind === 'error' && { color: colors.danger }]}>{title}</Text>
      {message ? <Text style={styles.message}>{message}</Text> : null}
      {actions && actions.length > 0 ? (
        <View style={styles.actions}>
          {actions.map((a) => (
            <Pressable
              key={a.label}
              onPress={a.onPress}
              accessibilityRole="button"
              style={[styles.btn, a.primary && styles.btnPrimary]}
            >
              <Text style={[styles.btnText, a.primary && styles.btnPrimaryText]}>{a.label}</Text>
            </Pressable>
          ))}
        </View>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  box: { alignItems: 'center', justifyContent: 'center', gap: spacing.md, padding: spacing.xl },
  compact: { paddingVertical: spacing.xl, paddingHorizontal: spacing.lg },
  icon: { fontSize: 36 },
  title: { fontSize: 16, fontWeight: '700', color: colors.text, textAlign: 'center' },
  message: { fontSize: 14, color: colors.subText, textAlign: 'center', lineHeight: 21 },
  actions: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'center', gap: spacing.sm },
  btn: {
    minHeight: 44,
    paddingHorizontal: spacing.lg,
    borderRadius: radius.md,
    borderWidth: 1,
    borderColor: colors.border,
    backgroundColor: colors.surface,
    alignItems: 'center',
    justifyContent: 'center',
  },
  btnPrimary: { backgroundColor: colors.primary, borderColor: colors.primary },
  btnText: { fontSize: 14, fontWeight: '600', color: colors.text },
  btnPrimaryText: { color: '#fff' },
});
