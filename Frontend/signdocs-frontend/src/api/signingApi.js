import axios from "axios";

const BASE_URL = "http://localhost:8080/api/public";

export const validateSigningToken = (token) =>
  axios.get(`${BASE_URL}/sign/${token}`);

export const submitSignature = (token, payload) =>
  axios.post(`${BASE_URL}/sign/${token}`, payload);