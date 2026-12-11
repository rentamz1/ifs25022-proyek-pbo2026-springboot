import { UserConfigFn } from 'vite';
import { overrideVaadinConfig } from './vite.generated';

const customConfig: UserConfigFn = () => ({
  build: { sourcemap: true },
});

export default overrideVaadinConfig(customConfig);
