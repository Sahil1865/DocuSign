import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  getDocumentById,
  getAuditLogs,
  downloadDocument
} from "../api/documentApi";
import api from "../api/axios";
import Navbar from "../components/Navbar";

const DocumentDetails = () => {
  const { id } = useParams();

  const [doc, setDoc] = useState(null);
  const [auditLogs, setAuditLogs] = useState([]);
  const [signingRequests, setSigningRequests] = useState([]);
  const [recipientEmail, setRecipientEmail] = useState("");
  const [generatedLink, setGeneratedLink] = useState("");

  useEffect(() => {
    fetchDocument();
    fetchAuditLogs();
    fetchSigningRequests();
  }, [id]);

  const fetchDocument = async () => {
    try {
      const response = await getDocumentById(id);
      setDoc(response.data);
    } catch (err) {
      console.error("Error fetching document:", err);
    }
  };

  const fetchAuditLogs = async () => {
    try {
      const response = await getAuditLogs(id);
      setAuditLogs(response.data);
    } catch (err) {
      console.error("Error fetching audit logs:", err);
    }
  };

  const fetchSigningRequests = async () => {
    try {
      const response = await api.get(
        `/signing-requests/document/${id}`
      );
      setSigningRequests(response.data);
    } catch (err) {
      console.error("Error fetching signing requests:", err);
    }
  };

  const handleDownload = async () => {
    try {
      const response = await downloadDocument(id);
      const url = window.URL.createObjectURL(
        new Blob([response.data])
      );
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `${doc.title}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err) {
      console.error("Download failed:", err);
    }
  };

  const handleCreateSigningRequest = async () => {
    try {
      const response = await api.post(`/signing-requests/${id}`, {
        recipientEmail
      });

      const signingLink = `http://localhost:5173/public/sign/${response.data.token}`;
      setGeneratedLink(signingLink);
      setRecipientEmail("");
      fetchSigningRequests();
      fetchDocument();
    } catch (err) {
      console.error("Signing request failed:", err);
    }
  };

  const handleSelfSign = async () => {
    try {
      const response = await api.post(`/signing-requests/${id}`, {
        recipientEmail: doc.ownerEmail || ""
      });

      const signingLink = `http://localhost:5173/public/sign/${response.data.token}`;
      window.open(signingLink, "_blank");
    } catch (err) {
      console.error("Self sign failed:", err);
    }
  };

  const copyLink = (token) => {
    const link = `http://localhost:5173/public/sign/${token}`;
    navigator.clipboard.writeText(link);
    alert("Link copied");
  };

  if (!doc) {
    return (
      <>
        <Navbar />
        <div className="min-h-screen bg-black text-white p-10">
          Loading...
        </div>
      </>
    );
  }

  return (
    <>
      <Navbar />

      <div className="min-h-screen bg-black text-white p-10">
        <h1 className="text-3xl font-semibold mb-6">
          {doc.title}
        </h1>

        {/* Document Info */}
        <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-8">
          <p className="mb-2">
            <span className="text-gray-400">Status:</span>{" "}
            {doc.status}
          </p>

          <p className="mb-2">
            <span className="text-gray-400">Created:</span>{" "}
            {doc.createdAt}
          </p>

          <div className="flex gap-4 mt-4 flex-wrap">
            <button
              onClick={handleDownload}
              className="bg-white text-black px-4 py-2 rounded-lg hover:bg-gray-200 transition"
            >
              Download PDF
            </button>

            {(doc.status === "DRAFT" || doc.status === "SENT") && (
              <button
                onClick={handleSelfSign}
                className="bg-green-600 px-4 py-2 rounded-lg hover:bg-green-500 transition"
              >
                Self Sign
              </button>
            )}
          </div>
        </div>

        {/* Create Signing Request */}
        {(doc.status === "DRAFT" || doc.status === "SENT") && (
          <div className="bg-gray-900 border border-gray-800 rounded-xl p-6 mb-8">
            <h2 className="text-xl font-semibold mb-4">
              Create Signing Request
            </h2>

            <input
              type="email"
              placeholder="Recipient Email"
              value={recipientEmail}
              onChange={(e) => setRecipientEmail(e.target.value)}
              className="w-full mb-4 p-3 bg-gray-800 border border-gray-700 rounded-lg"
            />

            <button
              onClick={handleCreateSigningRequest}
              className="bg-blue-600 px-4 py-2 rounded-lg hover:bg-blue-500 transition"
            >
              Generate Signing Link
            </button>
          </div>
        )}

        {/* 🔥 Signing Requests Section */}
        <h2 className="text-xl font-semibold mb-4">
          Signing Requests
        </h2>

        <div className="space-y-3 mb-10">
          {signingRequests.length === 0 && (
            <p className="text-gray-400">
              No signing requests yet.
            </p>
          )}

          {signingRequests.map((req) => (
            <div
              key={req.id}
              className="bg-gray-900 border border-gray-800 rounded-lg p-4 flex justify-between items-center"
            >
              <div>
                <p className="font-medium">
                  {req.recipientEmail}
                </p>
                <p className="text-sm text-gray-400">
                  Status: {req.status}
                </p>
                {req.signedAt && (
                  <p className="text-sm text-green-400">
                    Signed: {req.signedAt}
                  </p>
                )}
                {req.expiresAt && (
                  <p className="text-sm text-gray-400">
                    Expires: {req.expiresAt}
                  </p>
                )}
              </div>

              {req.status === "PENDING" && (
                <button
                  onClick={() => copyLink(req.token)}
                  className="bg-white text-black px-3 py-1 rounded"
                >
                  Copy Link
                </button>
              )}
            </div>
          ))}
        </div>

        {/* Audit History */}
        <h2 className="text-xl font-semibold mb-4">
          Audit History
        </h2>

        <div className="space-y-3">
          {auditLogs.length === 0 && (
            <p className="text-gray-400">
              No audit activity yet.
            </p>
          )}

          {auditLogs.map((log) => (
            <div
              key={log.id || `${log.timestamp}-${log.action}`}
              className="bg-gray-900 border border-gray-800 rounded-lg p-4"
            >
              <p>{log.action}</p>
              <p className="text-sm text-gray-400">
                {log.timestamp}
              </p>
            </div>
          ))}
        </div>
      </div>
    </>
  );
};

export default DocumentDetails;