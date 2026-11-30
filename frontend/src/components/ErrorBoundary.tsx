// 화면을 그리다 예상치 못한 오류가 나도 하얀 빈 화면 대신 안내를 보여 준다. (FE-15)
import { Component, type ReactNode } from 'react';
import StateView from './StateView';

interface State {
  failed: boolean;
}

export default class ErrorBoundary extends Component<{ children: ReactNode }, State> {
  state: State = { failed: false };

  static getDerivedStateFromError(): State {
    return { failed: true };
  }

  componentDidCatch(error: unknown) {
    console.error('화면 오류', error);
  }

  render() {
    if (!this.state.failed) return this.props.children;
    return (
      <StateView
        kind="error"
        title="문제가 생겼어요"
        message="화면을 그리는 중에 오류가 났어요. 새로고침하면 대부분 해결돼요."
        actions={[{ label: '새로고침', primary: true, onPress: () => window.location.reload() }]}
      />
    );
  }
}
