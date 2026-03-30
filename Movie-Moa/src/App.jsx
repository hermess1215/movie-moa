import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Navbar from './components/common/Navbar';
import MainPage from './pages/MainPage';

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<MainPage />} />
        {/* 추후 구현 예정 */}
        {/* <Route path="/movies/:movieId" element={<MovieDetailPage />} /> */}
        {/* <Route path="/login" element={<LoginPage />} /> */}
        {/* <Route path="/signup" element={<SignupPage />} /> */}
        {/* <Route path="/map" element={<MapPage />} /> */}
        {/* <Route path="/mypage" element={<MyPage />} /> */}
        {/* <Route path="/search" element={<SearchPage />} /> */}
      </Routes>
    </BrowserRouter>
  );
}

export default App;
