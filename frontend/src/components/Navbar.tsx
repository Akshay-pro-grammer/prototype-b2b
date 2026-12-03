import { NavLink } from 'react-router-dom';

export function Navbar() {
  return (
    <nav className="bg-white border-b border-border-light shadow-card sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          <div className="flex items-center">
            <h1 className="text-xl font-bold text-text-primary">Bench Matcher</h1>
          </div>
          <div className="flex items-center gap-1">
            <NavLink
              to="/employee"
              className={({ isActive }) =>
                `nav-link ${isActive ? 'nav-link-active' : 'nav-link-inactive'}`
              }
            >
              Employee Portal
            </NavLink>
            <NavLink
              to="/pm"
              className={({ isActive }) =>
                `nav-link ${isActive ? 'nav-link-active' : 'nav-link-inactive'}`
              }
            >
              PM Portal
            </NavLink>
          </div>
        </div>
      </div>
    </nav>
  );
}