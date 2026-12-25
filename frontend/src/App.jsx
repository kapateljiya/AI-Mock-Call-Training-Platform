import { Navigate, Route, Routes } from 'react-router-dom';
import { homePathFor, useAuth } from './AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Login from './pages/Login';
import Signup from './pages/Signup';
import TraineeHome from './pages/TraineeHome';
import ScenarioList from './pages/ScenarioList';
import ScenarioEditor from './pages/ScenarioEditor';
import AdminUsers from './pages/AdminUsers';

function Landing() {
  const { user } = useAuth();
  return <Navigate to={user ? homePathFor(user.role) : '/login'} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<Login />} />
      <Route path="/signup" element={<Signup />} />

      <Route element={<ProtectedRoute roles={['TRAINEE']} />}>
        <Route path="/trainee" element={<TraineeHome />} />
      </Route>

      <Route element={<ProtectedRoute roles={['TRAINER', 'ADMIN']} />}>
        <Route path="/trainer" element={<ScenarioList />} />
        <Route path="/trainer/scenarios/new" element={<ScenarioEditor />} />
        <Route path="/trainer/scenarios/:id" element={<ScenarioEditor />} />
      </Route>

      <Route element={<ProtectedRoute roles={['ADMIN']} />}>
        <Route path="/admin" element={<AdminUsers />} />
      </Route>

      <Route path="*" element={<Landing />} />
    </Routes>
  );
}
