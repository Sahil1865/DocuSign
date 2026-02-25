import api from "./axios";

export const getDocuments = () => api.get("/documents");

export const getDocumentById = (id) =>
  api.get(`/documents/${id}`);

export const getAuditLogs = (id) =>
  api.get(`/documents/${id}/audit`);

export const uploadDocument = (formData) =>
  api.post("/documents", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });

export const downloadDocument = (id) =>
  api.get(`/documents/${id}/download`, {
    responseType: "blob",
  });

export const deleteDocument = (id) =>
  api.delete(`/documents/${id}`);
