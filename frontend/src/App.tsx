import { Routes, Route } from 'react-router-dom';
import { Navbar } from './components/Navbar';
import { EmployeePortal } from './pages/EmployeePortal';
import { PmPortal } from './pages/PmPortal';

function App() {
  return (
    <div className="page-container">
      <Navbar />
      <Routes>
        <Route path="/employee" element={<EmployeePortal />} />
        <Route path="/pm" element={<PmPortal />} />
        <Route path="/" element={<EmployeePortal />} />
      </Routes>
    </div>
  );
}

export default App;