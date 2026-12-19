import { useEffect, useState } from "react";
import {
  Star,
  MessageSquare,
  Send,
  CheckCircle,
  Clock,
  RefreshCw
} from "lucide-react";

import {
  getPendingFeedback,
  getReporterFeedback,
  submitFeedback
} from "../services/reporterService";

export default function Feedback({ reporterId }) {
  const [pending, setPending] = useState([]);
  const [history, setHistory] = useState([]);
  const [ratings, setRatings] = useState({});
  const [comments, setComments] = useState({});
  const [loading, setLoading] = useState(true);
  const [submittingId, setSubmittingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Initial feedback loading
  useEffect(() => {
    let cancelled = false;

    const fetchFeedback = async () => {
      if (!reporterId) {
        setError("Reporter information is unavailable.");
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError("");

        const results = await Promise.all([
          getPendingFeedback(reporterId),
          getReporterFeedback(reporterId)
        ]);

        if (!cancelled) {
          setPending(
            Array.isArray(results[0]) ? results[0] : []
          );

          setHistory(
            Array.isArray(results[1]) ? results[1] : []
          );
        }
      } catch (err) {
        console.error("Feedback loading error:", err);

        if (!cancelled) {
          setError("Unable to load feedback. Please try again.");
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    fetchFeedback();

    return () => {
      cancelled = true;
    };
  }, [reporterId]);

  // Refresh feedback
  const handleRefresh = async () => {
    try {
      setLoading(true);
      setError("");

      const results = await Promise.all([
        getPendingFeedback(reporterId),
        getReporterFeedback(reporterId)
      ]);

      setPending(
        Array.isArray(results[0]) ? results[0] : []
      );

      setHistory(
        Array.isArray(results[1]) ? results[1] : []
      );
    } catch (err) {
      console.error("Feedback refresh error:", err);
      setError("Unable to refresh feedback. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  // Submit feedback
  const handleSubmit = async (workOrderId) => {
    const rating = ratings[workOrderId];
    const comment = comments[workOrderId] || "";

    if (!rating) {
      alert("Please select a star rating.");
      return;
    }

    try {
      setSubmittingId(workOrderId);
      setSuccess("");

      await submitFeedback({
        reporterId: reporterId,
        workOrderId: workOrderId,
        rating: rating,
        comments: comment
      });

      setSuccess("Your feedback was submitted successfully.");

      setRatings((previous) => {
        const updated = { ...previous };
        delete updated[workOrderId];
        return updated;
      });

      setComments((previous) => {
        const updated = { ...previous };
        delete updated[workOrderId];
        return updated;
      });

      await handleRefresh();

    } catch (err) {
      console.error("Feedback submission error:", err);

      alert(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to submit feedback. Please try again."
      );
    } finally {
      setSubmittingId(null);
    }
  };

  const averageRating =
    history.length > 0
      ? (
          history.reduce(
            (total, item) => total + Number(item.rating || 0),
            0
          ) / history.length
        ).toFixed(1)
      : "0.0";

  if (loading) {
    return (
      <div className="feedback-loading">
        Loading feedback...
      </div>
    );
  }

  if (error) {
    return (
      <div className="feedback-error">
        <p>{error}</p>

        <button onClick={handleRefresh}>
          Try Again
        </button>
      </div>
    );
  }

  return (
    <div className="feedback-page">

      <div className="feedback-heading">
        <div>
          <h1>Feedback</h1>
          <p>
            Share your experience with our water service team.
          </p>
        </div>

        <MessageSquare size={30} />
      </div>

      <div className="feedback-summary">

        <div className="feedback-stat-card">
          <MessageSquare size={25} />

          <div>
            <p>Total Feedback</p>
            <h2>{history.length}</h2>
          </div>
        </div>

        <div className="feedback-stat-card">
          <Star size={25} />

          <div>
            <p>Average Rating</p>
            <h2>{averageRating} / 5</h2>
          </div>
        </div>

        <div className="feedback-stat-card">
          <Clock size={25} />

          <div>
            <p>Pending Feedback</p>
            <h2>{pending.length}</h2>
          </div>
        </div>

      </div>

      {success && (
        <div className="feedback-success">
          <CheckCircle size={18} />
          {success}
        </div>
      )}

      <div className="feedback-section-heading">
        <div>
          <h2>Pending Feedback</h2>
          <p>
            Rate the service provided for your resolved complaints.
          </p>
        </div>

        <button
          className="feedback-refresh"
          onClick={handleRefresh}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      {pending.length === 0 ? (

        <div className="feedback-empty">
          <CheckCircle size={40} />

          <h3>No pending feedback</h3>

          <p>
            There are no resolved complaints waiting for your feedback.
          </p>
        </div>

      ) : (

        <div className="pending-feedback-list">

          {pending.map((item) => (

            <div
              className="pending-feedback-card"
              key={item.workOrderId}
            >

              <div className="feedback-complaint-info">

                <span>Complaint #{item.issueId}</span>

                <h3>{item.category}</h3>

                <p>{item.description}</p>

                <small>{item.address}</small>

              </div>

              <div className="feedback-rating-area">

                <h4>Rate the service</h4>

                <div className="feedback-stars">

                  {[1, 2, 3, 4, 5].map((star) => (

                    <button
                      key={star}
                      type="button"
                      onClick={() =>
                        setRatings((previous) => ({
                          ...previous,
                          [item.workOrderId]: star
                        }))
                      }
                      className={
                        star <= (ratings[item.workOrderId] || 0)
                          ? "star selected"
                          : "star"
                      }
                    >
                      <Star size={27} fill="currentColor" />
                    </button>

                  ))}

                </div>

                <p className="rating-description">
                  {ratings[item.workOrderId]
                    ? `${ratings[item.workOrderId]} out of 5 stars`
                    : "Select your rating"}
                </p>

                <textarea
                  placeholder="Share your experience (optional)..."
                  value={comments[item.workOrderId] || ""}
                  onChange={(event) =>
                    setComments((previous) => ({
                      ...previous,
                      [item.workOrderId]: event.target.value
                    }))
                  }
                />

                <button
                  className="submit-feedback-button"
                  onClick={() =>
                    handleSubmit(item.workOrderId)
                  }
                  disabled={submittingId === item.workOrderId}
                >
                  <Send size={16} />

                  {submittingId === item.workOrderId
                    ? "Submitting..."
                    : "Submit Feedback"}
                </button>

              </div>

            </div>

          ))}

        </div>

      )}

      <div className="feedback-section-heading history-heading">

        <div>
          <h2>Feedback History</h2>
          <p>Your previously submitted feedback.</p>
        </div>

      </div>

      {history.length === 0 ? (

        <div className="feedback-empty">
          <MessageSquare size={35} />

          <h3>No feedback submitted yet</h3>

          <p>
            Your submitted feedback will appear here.
          </p>
        </div>

      ) : (

        <div className="feedback-history-list">

          {history.map((item) => (

            <div
              className="feedback-history-card"
              key={item.id}
            >

              <div className="history-card-heading">

                <h3>Complaint #{item.issueId}</h3>

                <span>
                  {item.rating} / 5
                  <Star size={15} fill="currentColor" />
                </span>

              </div>

              <p>
                {item.comments || "No comments provided."}
              </p>

              <small>
                Submitted:{" "}
                {item.createdAt
                  ? new Date(item.createdAt).toLocaleDateString("en-IN")
                  : "Date unavailable"}
              </small>

            </div>

          ))}

        </div>

      )}

    </div>
  );
}