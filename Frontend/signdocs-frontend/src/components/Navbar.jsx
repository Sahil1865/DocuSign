import { useContext } from "react";
import { AuthContext } from "../context/AuthContext";
import { Link } from "react-router-dom";

const Navbar = () => {
  const { token, logout } = useContext(AuthContext);


  return (
    <nav className="bg-black text-white px-8 py-4 flex justify-between items-center border-b border-gray-800">
      <h1 className="text-xl font-bold">
        <Link to="/">SignDocs</Link>
      </h1>

      <div className="space-x-4">
        {token ? (
          <>
            <Link to="/" className="hover:underline">
              Dashboard
            </Link>

            <button
              onClick={logout}
              className="bg-white text-black px-4 py-2 rounded-lg hover:bg-gray-200 transition"
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="hover:underline">
              Login
            </Link>

            <Link
              to="/register"
              className="bg-white text-black px-4 py-2 rounded-lg hover:bg-gray-200 transition"
            >
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  );
};

export default Navbar;