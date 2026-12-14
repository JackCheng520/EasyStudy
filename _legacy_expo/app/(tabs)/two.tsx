import { Redirect } from 'expo-router';

/** 模板残留路由，隐藏后重定向到首页 */
export default function TwoRedirect() {
  return <Redirect href="/(tabs)" />;
}
