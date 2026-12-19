import React, { useEffect, useState } from "react";

function Certificate() {
    const [certificates, setCertificates] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchCertificates();
    }, []);

    const fetchCertificates = async () => {
        try {
            const token = localStorage.getItem("token");

            const response = await fetch(
                "http://localhost:8082/api/certificates/my-certificates",
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Unable to fetch certificates");
            }

            const data = await response.json();
            setCertificates(data);

        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    if (loading) {
        return <h2>Loading certificates...</h2>;
    }

    return (
        <div style={{ padding: "30px" }}>
            <h1>🏆 My Certificates</h1>

            {certificates.length === 0 ? (
                <p>No certificates available yet.</p>
            ) : (
                certificates.map((certificate) => (
                    <div
                        key={certificate.id}
                        style={{
                            border: "2px solid #4CAF50",
                            borderRadius: "12px",
                            padding: "25px",
                            marginTop: "20px",
                            maxWidth: "600px",
                            backgroundColor: "#f0fff4"
                        }}
                    >
                        <h2>Certificate of Completion</h2>

                        <p>Congratulations!</p>

                        <h3>{certificate.studentName}</h3>

                        <p>Successfully completed</p>

                        <h2>{certificate.courseName}</h2>

                        <p>
                            Certificate ID: {certificate.certificateId}
                        </p>

                        <p>
                            Issued On:{" "}
                            {new Date(certificate.issuedAt).toLocaleDateString()}
                        </p>
                    </div>
                ))
            )}
        </div>
    );
}

export default Certificate;