import { useEffect, useState } from "react";
import {
  getDocuments,
  uploadDocument,
  deleteDocument
} from "../api/documentApi";
import { Link } from "react-router-dom";
import Navbar from "../components/Navbar";

const Dashboard = () => {
  const [documents, setDocuments] = useState([]);

  useEffect(() => {
    fetchDocuments();
  }, []);

  const handleDelete = async (id) => {
  try {
    await deleteDocument(id);
    fetchDocuments();
  } catch (err) {
    console.error("Delete failed:", err);
  }
};

  const handleUpload = async (e) => {
  const file = e.target.files[0];
  if (!file) return;
  if (file.type !== "application/pdf") {
  alert("Only PDF files allowed");
  return;
  }

  const formData = new FormData();
  formData.append("file", file);
  formData.append("title", file.name);

  try {
    await uploadDocument(formData);
    fetchDocuments();
  } catch (err) {
    console.error("Upload failed:", err);
  }
};

  const fetchDocuments = async () => {
    try {
      const response = await getDocuments();
      setDocuments(response.data);
    } catch (err) {
      console.error(err);
    }
  };

  return (
    <>
      <Navbar />

      <div className="min-h-screen bg-black text-white p-10">
        <h1 className="text-3xl font-semibold mb-6">
          Your Documents
        </h1>

      <div className="mb-6">
        <label className="cursor-pointer bg-white text-black px-6 py-3 rounded-lg font-medium hover:bg-gray-200 transition">
          Upload Document
          <input
            type="file"
            className="hidden"
            onChange={handleUpload}
          />
        </label>
      </div>

        {documents.length === 0 && (
          <p className="text-gray-400">
            No documents uploaded yet.
          </p>
        )}

        <div className="grid gap-4">
          {documents.map((doc) => (
            <Link
              key={doc.id}
              to={`/documents/${doc.id}`}
              className="p-4 bg-gray-900 border border-gray-800 rounded-xl hover:border-gray-600 transition"
            >
              <div className="flex justify-between items-center">
  <div>
    <h2>{doc.title}</h2>
    <p>Status: {doc.status}</p>
  </div>

  {doc.status !== "COMPLETED" && (
  <button
    onClick={(e) => {
      e.preventDefault();
      handleDelete(doc.id);
    }}
    className="text-red-500 hover:text-red-400"
  >
    🗑
  </button>
)}
</div>
            </Link>
          ))}
        </div>
      </div>
    </>
  );
};

export default Dashboard;