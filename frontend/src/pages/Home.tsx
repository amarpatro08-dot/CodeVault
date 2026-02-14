import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Home() {
  const { isAuthenticated } = useAuth()

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gray-50 px-4">
      <h1 className="text-4xl font-bold text-indigo-600">CodeVault</h1>
      <p className="mt-2 text-center text-gray-600">Collaborative Code Snippet Manager</p>
      <div className="mt-8 flex gap-4">
        {isAuthenticated ? (
          <Link
            to="/dashboard"
            className="rounded-md bg-indigo-600 px-6 py-2 font-medium text-white hover:bg-indigo-700"
          >
            Go to Dashboard
          </Link>
        ) : (
          <>
            <Link
              to="/login"
              className="rounded-md bg-indigo-600 px-6 py-2 font-medium text-white hover:bg-indigo-700"
            >
              Sign in
            </Link>
            <Link
              to="/register"
              className="rounded-md border border-indigo-600 px-6 py-2 font-medium text-indigo-600 hover:bg-indigo-50"
            >
              Register
            </Link>
          </>
        )}
      </div>
    </div>
  )
}
