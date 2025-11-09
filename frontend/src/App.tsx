import { BrowserRouter } from 'react-router-dom';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';

import AppRouter from '@/router';
import { useAuthBootstrap } from '@/hooks/useAuthBootstrap';

function App() {
  useAuthBootstrap();

  return (
    <BrowserRouter>
      <AppRouter />
      <ReactQueryDevtools initialIsOpen={false} position="bottom-right" />
    </BrowserRouter>
  );
}

export default App;
