import { useEffect, useState } from "react";
import {
  getReporterComplaints,
  getComplaintDetails,
  getComplaintTimeline
} from "../services/reporterService";

import {
  Droplets,
  ClipboardList,
  Clock,
  CheckCircle2,
  AlertCircle,
  MapPin,
  CalendarDays,
  ArrowRight,
  X,
  Activity
} from "lucide-react";

function MyComplaints({ reporterId }) {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [selectedComplaint, setSelectedComplaint] = useState(null);
  const [details, setDetails] = useState(null);
  const [timeline, setTimeline] = useState([]);
  const [detailsLoading, setDetailsLoading] = useState(false);

  useEffect(() => {
    const fetchComplaints = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await getReporterComplaints(reporterId);

        const list = Array.isArray(response)
          ? response
          : response?.data || response?.issues || [];

        setComplaints(list);
      } catch (err) {
        console.error(err);
        setError("Unable to load complaints.");
      } finally {
        setLoading(false);
      }
    };

    if (reporterId) fetchComplaints();
  }, [reporterId]);

  const openDetails = async (complaint) => {
    const issueId = complaint.id ?? complaint.issueId;

    setSelectedComplaint(complaint);
    setDetails(null);
    setTimeline([]);
    setDetailsLoading(true);

    try {
      const [detailsResponse, timelineResponse] = await Promise.all([
        getComplaintDetails(reporterId, issueId),
        getComplaintTimeline(issueId, reporterId)
      ]);

      setDetails(detailsResponse);

      const events = Array.isArray(timelineResponse)
        ? timelineResponse
        : timelineResponse?.data || timelineResponse?.timeline || [];

      setTimeline(events);
    } catch (err) {
      console.error("Complaint details error:", err);
      setDetails(complaint);
    } finally {
      setDetailsLoading(false);
    }
  };

  const closeDetails = () => {
    setSelectedComplaint(null);
    setDetails(null);
    setTimeline([]);
  };

  const total = complaints.length;

  const open = complaints.filter(
    c => c.status === "OPEN"
  ).length;

  const inProgress = complaints.filter(
    c => ["ASSIGNED", "ACCEPTED", "IN_PROGRESS"].includes(c.status)
  ).length;

  const resolved = complaints.filter(
    c => ["RESOLVED", "COMPLETED"].includes(c.status)
  ).length;

  if (loading) {
    return <div className="complaints-loading">Loading complaints...</div>;
  }

  if (error) {
    return <div className="complaints-error">{error}</div>;
  }

  return (
    <div className="my-complaints-page">

      <div className="complaints-heading">
        <div>
          <h1>My Complaints</h1>
          <p>Track and manage your reported water issues.</p>
        </div>

        <div className="heading-icon">
          <Droplets size={30} />
        </div>
      </div>

      <div className="complaint-stats">

        <div className="stat-card">
          <div className="stat-icon blue"><ClipboardList /></div>
          <div>
            <p>Total Complaints</p>
            <h2>{total}</h2>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon orange"><AlertCircle /></div>
          <div>
            <p>Open</p>
            <h2>{open}</h2>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon purple"><Clock /></div>
          <div>
            <p>In Progress</p>
            <h2>{inProgress}</h2>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon green"><CheckCircle2 /></div>
          <div>
            <p>Resolved</p>
            <h2>{resolved}</h2>
          </div>
        </div>

      </div>

      <div className="complaints-section-heading">
        <h2>Submitted Complaints</h2>
        <span>{total} complaints</span>
      </div>

      {complaints.length === 0 ? (

        <div className="no-complaints">
          <Droplets size={42} />
          <h3>No complaints yet</h3>
          <p>Your submitted complaints will appear here.</p>
        </div>

      ) : (

        <div className="complaints-grid">

          {complaints.map((complaint) => {

            const status = complaint.status || "OPEN";
            const issueId = complaint.id ?? complaint.issueId;

            return (
              <div className="modern-complaint-card" key={issueId}>

                <div className="complaint-card-top">
                  <div className="category-icon">
                    <Droplets size={22} />
                  </div>

                  <span className={`status-badge ${status.toLowerCase()}`}>
                    {status.replaceAll("_", " ")}
                  </span>
                </div>

                <h3>{complaint.category}</h3>

                <p className="complaint-description">
                  {complaint.description}
                </p>

                <div className="complaint-info">

                  <span>
                    <MapPin size={16} />
                    {complaint.address}
                  </span>

                  <span>
                    <CalendarDays size={16} />
                    {complaint.time
                      ? new Date(complaint.time).toLocaleDateString()
                      : "Date unavailable"}
                  </span>

                </div>

                <div className="complaint-card-footer">

                  <div>
                    <small>Complaint ID</small>
                    <strong>#{issueId}</strong>
                  </div>

                  <div>
                    <small>Priority</small>
                    <strong className="priority-medium">
                      {complaint.priority || "MEDIUM"}
                    </strong>
                  </div>

                  <button
                    className="view-details-btn"
                    onClick={() => openDetails(complaint)}
                  >
                    View Details <ArrowRight size={16} />
                  </button>

                </div>

              </div>
            );
          })}

        </div>
      )}

      {selectedComplaint && (

        <div className="details-overlay" onClick={closeDetails}>

          <div
            className="details-modal"
            onClick={(e) => e.stopPropagation()}
          >

            <div className="details-header">
              <div>
                <h2>Complaint Details</h2>
                <p>
                  Complaint #{selectedComplaint.id ?? selectedComplaint.issueId}
                </p>
              </div>

              <button onClick={closeDetails} className="close-details">
                <X />
              </button>
            </div>

            {detailsLoading ? (

              <p>Loading complaint details...</p>

            ) : (

              <>
                <div className="details-content">

                  <h3>{details?.category || selectedComplaint.category}</h3>

                  <p>
                    {details?.description || selectedComplaint.description}
                  </p>

                  <div className="detail-row">
                    <MapPin size={18} />
                    <span>
                      {details?.address || selectedComplaint.address}
                    </span>
                  </div>

                  <div className="detail-row">
                    <Activity size={18} />
                    <span>
                      Status: {details?.status || selectedComplaint.status}
                    </span>
                  </div>

                  <div className="detail-row">
                    <AlertCircle size={18} />
                    <span>
                      Priority: {details?.priority || selectedComplaint.priority}
                    </span>
                  </div>

                </div>

                <div className="timeline-section">

                  <h3>Complaint Timeline</h3>

                  {timeline.length === 0 ? (

                    <p className="empty-timeline">
                      No timeline updates available yet.
                    </p>

                  ) : (

                    timeline.map((event, index) => {

                      const eventStatus =
                        event.newStatus ||
                        event.status ||
                        event.action ||
                        event.eventType ||
                        "Complaint Update";

                      const eventDescription =
                        event.note ||
                        event.description ||
                        event.remarks ||
                        event.message ||
                        "No additional details.";

                      const eventTime =
                        event.assignedTime ||
                        event.time ||
                        event.createdAt ||
                        event.timestamp;

                      return (
                        <div
                          className="timeline-item"
                          key={event.id || index}
                        >

                          <div className="timeline-dot"></div>

                          <div>
                            <strong>
                              {eventStatus.replaceAll("_", " ")}
                            </strong>

                            <p>{eventDescription}</p>

                            {eventTime && (
                              <small>
                                {new Date(eventTime).toLocaleString()}
                              </small>
                            )}
                          </div>

                        </div>
                      );
                    })

                  )}

                </div>
              </>

            )}

          </div>

        </div>

      )}

    </div>
  );
}

export default MyComplaints;