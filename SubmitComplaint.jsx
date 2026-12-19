import { useState } from "react";
import {
  submitComplaint,
  uploadComplaintMedia,
} from "../services/reporterService";

export default function SubmitComplaint({ reporterId }) {
  const [formData, setFormData] = useState({
    category: "",
    description: "",
    address: "",
  });

  const [photo, setPhoto] = useState(null);
  const [preview, setPreview] = useState("");
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handlePhotoChange = (e) => {
    const selectedFile = e.target.files[0];

    if (!selectedFile) return;

    if (!selectedFile.type.startsWith("image/")) {
      setError("Please select a valid image.");
      e.target.value = "";
      return;
    }

    if (selectedFile.size > 5 * 1024 * 1024) {
      setError("Image size must be less than 5 MB.");
      e.target.value = "";
      return;
    }

    if (preview) {
      URL.revokeObjectURL(preview);
    }

    setError("");
    setPhoto(selectedFile);
    setPreview(URL.createObjectURL(selectedFile));
  };

  const handleRemovePhoto = () => {
    if (preview) {
      URL.revokeObjectURL(preview);
    }

    setPhoto(null);
    setPreview("");

    const fileInput = document.getElementById("complaint-photo");

    if (fileInput) {
      fileInput.value = "";
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setLoading(true);
    setMessage("");
    setError("");

    try {
      const response = await submitComplaint({
        reporterId: Number(reporterId),
        category: formData.category,
        description: formData.description,
        address: formData.address,
      });

      // reporterService returns response.data directly.
      const issueId =
        response?.id ??
        response?.issueId ??
        response?.data?.id ??
        response?.data?.issueId;

      if (!issueId) {
        console.error("Complaint creation response:", response);

        throw new Error(
          "Complaint was submitted, but its ID could not be identified. Check the browser console."
        );
      }

      if (photo) {
        try {
          await uploadComplaintMedia(
            issueId,
            reporterId,
            photo
          );

          setMessage(
            "Complaint submitted successfully and photograph uploaded!"
          );
        } catch (uploadError) {
          console.error("Photograph upload error:", uploadError);

          setMessage("Complaint submitted successfully!");

          setError(
            "Photograph upload failed: " +
            (uploadError.response?.data?.message ||
              uploadError.response?.data ||
              uploadError.message)
          );
        }
      } else {
        setMessage(
          "Your complaint has been submitted successfully!"
        );
      }

      setFormData({
        category: "",
        description: "",
        address: "",
      });

      handleRemovePhoto();

    } catch (err) {
      console.error("Complaint submission error:", err);

      setError(
        err.response?.data?.message ||
        err.response?.data ||
        err.message ||
        "Unable to submit complaint. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="content-card complaint-form-card">

      <h2>Submit a Complaint</h2>

      <p>Report a water-related problem in your area.</p>

      {message && (
        <div className="success-message">
          {message}
        </div>
      )}

      {error && (
        <div className="error-message">
          {String(error)}
        </div>
      )}

      <form onSubmit={handleSubmit} className="complaint-form">

        <label>Complaint Category</label>

        <select
          name="category"
          value={formData.category}
          onChange={handleChange}
          required
        >
          <option value="">Select complaint category</option>
          <option value="Water Leakage">Water Leakage</option>
          <option value="No Water Supply">No Water Supply</option>
          <option value="Contaminated Water">Contaminated Water</option>
          <option value="Low Water Pressure">Low Water Pressure</option>
          <option value="Pipeline Damage">Pipeline Damage</option>
          <option value="Other">Other</option>
        </select>

        <label>Complaint Description</label>

        <textarea
          name="description"
          placeholder="Describe the water-related problem..."
          value={formData.description}
          onChange={handleChange}
          rows="5"
          required
        />

        <label>Address / Location</label>

        <textarea
          name="address"
          placeholder="Enter the location where the problem occurred..."
          value={formData.address}
          onChange={handleChange}
          rows="3"
          required
        />

        <label>Upload Photograph (Optional)</label>

        <input
          id="complaint-photo"
          type="file"
          accept="image/*"
          onChange={handlePhotoChange}
        />

        {preview && (
          <div className="photo-preview">

            <p>Selected Photograph:</p>

            <img
              src={preview}
              alt="Complaint preview"
            />

            <button
              type="button"
              className="remove-photo-button"
              onClick={handleRemovePhoto}
            >
              Remove Photograph
            </button>

          </div>
        )}

        <button type="submit" disabled={loading}>
          {loading ? "Submitting..." : "Submit Complaint"}
        </button>

      </form>
    </div>
  );
}