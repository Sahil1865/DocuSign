import { useEffect, useRef, useState } from "react";
import { useParams } from "react-router-dom";
import { Document, Page, pdfjs } from "react-pdf";
import SignaturePad from "signature_pad";
import { DndContext, useDraggable } from "@dnd-kit/core";
import {
  validateSigningToken,
  submitSignature
} from "../api/signingApi";
import workerSrc from "pdfjs-dist/build/pdf.worker.min.mjs?url";

pdfjs.GlobalWorkerOptions.workerSrc = workerSrc;

function DraggableSignature({ image, position, setPosition, size, setSize }) {
  const { attributes, listeners, setNodeRef, transform } = useDraggable({
    id: "signature"
  });

  const style = {
    position: "absolute",
    left: position.x,
    top: position.y,
    width: size.width,
    height: size.height,
    transform: transform
      ? `translate(${transform.x}px, ${transform.y}px)`
      : undefined,
    cursor: "move"
  };

  return (
    <div ref={setNodeRef} style={style} {...listeners} {...attributes}>
      <img
        src={image}
        alt="signature"
        style={{ width: "100%", height: "100%" }}
      />

      {/* Resize Handle */}
      <div
        style={{
          position: "absolute",
          bottom: 0,
          right: 0,
          width: 15,
          height: 15,
          background: "blue",
          cursor: "nwse-resize"
        }}
        onMouseDown={(e) => {
          e.stopPropagation();
          const startX = e.clientX;
          const startY = e.clientY;
          const startWidth = size.width;
          const startHeight = size.height;

          const onMouseMove = (moveEvent) => {
            const newWidth =
              startWidth + (moveEvent.clientX - startX);
            const newHeight =
              startHeight + (moveEvent.clientY - startY);

            setSize({
              width: Math.max(50, newWidth),
              height: Math.max(30, newHeight)
            });
          };

          const onMouseUp = () => {
            window.removeEventListener("mousemove", onMouseMove);
            window.removeEventListener("mouseup", onMouseUp);
          };

          window.addEventListener("mousemove", onMouseMove);
          window.addEventListener("mouseup", onMouseUp);
        }}
      />
    </div>
  );
}

const PublicSign = () => {
  const { token } = useParams();

  const canvasRef = useRef(null);
  const signaturePadRef = useRef(null);
  const pdfContainerRef = useRef(null);

  const [signingInfo, setSigningInfo] = useState(null);
  const [pdfUrl, setPdfUrl] = useState(null);
  const [numPages, setNumPages] = useState(null);
  const [selectedPage, setSelectedPage] = useState(1);

  const [signatureImage, setSignatureImage] = useState(null);
  const [position, setPosition] = useState({ x: 100, y: 100 });
  const [boxSize, setBoxSize] = useState({ width: 150, height: 50 });

  useEffect(() => {
    loadSigningInfo();
  }, [token]);

 useEffect(() => {
     if (canvasRef.current) {
         signaturePadRef.current = new SignaturePad(canvasRef.current); 
        } 
    }, [signingInfo]);

  const loadSigningInfo = async () => {
    try {
      const res = await validateSigningToken(token);
      setSigningInfo(res.data);

      const pdfResponse = await fetch(
        `http://localhost:8080/api/public/download/${token}`
      );
      const blob = await pdfResponse.blob();
      setPdfUrl(URL.createObjectURL(blob));
    } catch {
      alert("Invalid or expired signing link.");
    }
  };

  const handleDrawComplete = () => {
    if (signaturePadRef.current.isEmpty()) return;
    const base64 = signaturePadRef.current.toDataURL("image/png");
    setSignatureImage(base64);
  };

  const handleSubmit = async () => {
    if (!signatureImage) {
      alert("Please draw and place your signature.");
      return;
    }

    const containerRect =
      pdfContainerRef.current.getBoundingClientRect();

    const pdfHeight = containerRect.height;

    const pdfX = position.x;
    const pdfY =
      pdfHeight - (position.y + boxSize.height);

    const cleanedBase64 =
      signatureImage.replace("data:image/png;base64,", "");

    await submitSignature(token, {
      pageNumber: selectedPage - 1,
      positionX: pdfX,
      positionY: pdfY,
      width: boxSize.width,
      height: boxSize.height,
      base64SignatureImage: cleanedBase64
    });

    alert("Document signed successfully!");
    window.location.reload();
  };

  if (!signingInfo)
    return (
      <div className="bg-black text-white min-h-screen flex items-center justify-center">
        Loading...
      </div>
    );

  return (
    <div className="bg-black text-white min-h-screen p-6">
      <h1 className="text-2xl mb-4">
        Sign: {signingInfo.documentTitle}
      </h1>

      {/* Page Selector */}
      <div className="mb-4">
        <label>Select Page: </label>
        <select
          value={selectedPage}
          onChange={(e) =>
            setSelectedPage(Number(e.target.value))
          }
          className="bg-gray-800 p-2 rounded"
        >
          {Array.from(new Array(numPages), (_, i) => (
            <option key={i} value={i + 1}>
              Page {i + 1}
            </option>
          ))}
        </select>
      </div>

      {/* PDF Preview */}
      <div
        ref={pdfContainerRef}
        className="relative border bg-white inline-block"
      >
        <Document
          file={pdfUrl}
          onLoadSuccess={({ numPages }) =>
            setNumPages(numPages)
          }
        >
          <Page
            pageNumber={selectedPage}
            renderTextLayer={false}
            renderAnnotationLayer={false}
          />
        </Document>

        <DndContext
          onDragEnd={(event) => {
            const { delta } = event;
            setPosition((prev) => ({
              x: prev.x + delta.x,
              y: prev.y + delta.y
            }));
          }}
        >
          {signatureImage && (
            <DraggableSignature
              image={signatureImage}
              position={position}
              setPosition={setPosition}
              size={boxSize}
              setSize={setBoxSize}
            />
          )}
        </DndContext>
      </div>

      {/* Draw Signature */}
      <div className="mt-6">
        <canvas
          ref={canvasRef}
          width={500}
          height={200}
          className="bg-white rounded"
        />
        <div className="flex gap-4 mt-2">
          <button
            onClick={() =>
              signaturePadRef.current.clear()
            }
            className="bg-gray-700 px-4 py-2 rounded"
          >
            Clear
          </button>
          <button
            onClick={handleDrawComplete}
            className="bg-blue-600 px-4 py-2 rounded"
          >
            Use Signature
          </button>
        </div>
      </div>

      <button
        onClick={handleSubmit}
        className="mt-6 bg-green-600 px-6 py-3 rounded"
      >
        Submit Signature
      </button>
    </div>
  );
};

export default PublicSign;