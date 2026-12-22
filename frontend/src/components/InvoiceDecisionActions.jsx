import { useState } from "react";

import {correctInvoice,approveInvoice,rejectInvoice,DEMO_MODE} from "../api/invoiceApi";

import { apiError } from "../api/axiosClient";

const fields = [
    ["vendorName", "Vendor name", "text"],
    ["invoiceNumber", "Invoice number", "text"],
    ["invoiceDate", "Invoice date", "date"],
    ["dueDate", "Due date", "date"],
    ["currency", "Currency", "text"],
    ["subtotal", "Subtotal", "number"],
    ["taxAmount", "Tax amount", "number"],
    ["discountAmount", "Discount amount", "number"],
    ["shippingAmount", "Shipping amount", "number"],
    ["totalAmount", "Total amount", "number"]
];

const editableStatuses = [
    "EXTRACTED",
    "READY_FOR_APPROVAL",
    "NEEDS_REVIEW",
    "POTENTIAL_DUPLICATE"
];

const lockedStatuses = [
    "APPROVED",
    "REJECTED",
    "PROCESSING",
    "DOCUMENT_PROCESSING"
];

const clean = value =>
    String(value ?? "").trim() || null;

export default function InvoiceDecisionActions({
    invoice,
    onUpdated,
    disabled = false,
    onBusyChange
}) {

    const [mode, setMode] = useState(null);
    const [draft, setDraft] = useState({});
    const [items, setItems] = useState([]);
    const [reason, setReason] = useState("");
    const [confirmed, setConfirmed] = useState(false);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const blocked =
        disabled || busy || DEMO_MODE || invoice.version == null;

    function openAction(action) {

        setMode(action);
        setReason("");
        setConfirmed(false);
        setMessage("");
        setError("");

        if (action === "edit") {

            setDraft(Object.fromEntries(
                fields.map(([key]) => [
                    key, invoice[key] ?? ""
                ])
            ));

            setItems(
                (invoice.lineItems || []).map(item => ({
                    id: item.id,
                    description: item.description ?? "",
                    quantity: item.quantity ?? "",
                    unitPrice: item.unitPrice ?? "",
                    amount: item.amount ?? ""
                }))
            );
        }
    }

    function updateItem(index, field, value) {

        setItems(previous =>
            previous.map((item, i) =>
                i === index
                    ? { ...item, [field]: value }
                    : item
            )
        );
    }

    async function handleSubmit(event) {

        event.preventDefault();

        if (blocked || !reason.trim()) return;

        setBusy(true);
        onBusyChange?.(true);
        setError("");
        setMessage("");

        try {

            const id = invoice.id ?? invoice.invoiceId;

            let updated;

            if (mode === "edit") {

                updated = await correctInvoice(id, {

                    version: invoice.version,

                    ...Object.fromEntries(
                        fields.map(([key]) => [
                            key, clean(draft[key])
                        ])
                    ),

                    lineItems: items.map(item => ({

                        id: item.id ?? null,
                        description: clean(item.description),
                        quantity: clean(item.quantity),
                        unitPrice: clean(item.unitPrice),
                        amount: clean(item.amount)
                    })),

                    reason: reason.trim()
                });

                setMessage(
                    "Invoice corrected and revalidated: "
                    + updated.status
                );

            } else {

                const payload = {

                    version: invoice.version,
                    reason: reason.trim(),
                    confirmed
                };

                updated = mode === "approve"

                    ? await approveInvoice(id, payload)

                    : await rejectInvoice(id, payload);

                if (mode === "approve") {

                    setMessage(

                        updated.status === "APPROVED"

                            ? "Invoice approved successfully."

                            : "Approval blocked. New status: "
                                + updated.status
                    );

                } else {

                    setMessage("Invoice rejected.");
                }
            }

            onUpdated(updated);
            setMode(null);

        } catch (err) {

            setError(apiError(err));

        } finally {

            setBusy(false);
            onBusyChange?.(false);
        }
    }

    return (

        <section className="decision-actions">

            <div className="decision-toolbar">

                <button
                    className="button secondary compact"
                    disabled={
                        blocked ||
                        !editableStatuses.includes(invoice.status)
                    }
                    onClick={() => openAction("edit")}
                >
                    Edit & recheck
                </button>

                <button
                    className="button reject-button compact"
                    disabled={
                        blocked ||
                        lockedStatuses.includes(invoice.status)
                    }
                    onClick={() => openAction("reject")}
                >
                    Reject
                </button>

                <button
                    className="button primary compact"
                    disabled={
                        blocked ||
                        invoice.status !== "READY_FOR_APPROVAL"
                    }
                    onClick={() => openAction("approve")}
                >
                    Approve
                </button>

            </div>

            {DEMO_MODE && (
                <p className="small muted">
                    Decision actions are available in live mode.
                </p>
            )}

            {!DEMO_MODE && invoice.version == null && (
                <p className="small muted">
                    Invoice version is missing. Update the backend DTO.
                </p>
            )}

            {message && (
                <div className="note" role="status">
                    {message}
                </div>
            )}

            {error && (
                <div className="alert error" role="alert">
                    {error}
                </div>
            )}

            {mode && (

                <form
                    className="decision-form"
                    onSubmit={handleSubmit}
                >

                    <h3>

                        {mode === "edit"
                            ? "Correct invoice"
                            : mode === "approve"
                                ? "Approve invoice"
                                : "Reject invoice"}

                    </h3>

                    {mode === "edit" && (

                        <>

                            <div className="correction-fields">

                                {fields.map(([key, label, type]) => (

                                    <label key={key}>

                                        {label}

                                        <input
                                            type={type}
                                            step={
                                                type === "number"
                                                    ? "0.0001"
                                                    : undefined
                                            }
                                            value={draft[key] ?? ""}
                                            disabled={busy}
                                            onChange={e =>

                                                setDraft(previous => ({

                                                    ...previous,
                                                    [key]: e.target.value
                                                }))
                                            }
                                        />

                                    </label>

                                ))}

                            </div>

                            <h3>Correct line items</h3>

                            {items.map((item, index) => (

                                <div
                                    className="correction-line"
                                    key={item.id ?? `new-${index}`}
                                >

                                    {[
                                        ["description", "Description"],
                                        ["quantity", "Quantity"],
                                        ["unitPrice", "Unit price"],
                                        ["amount", "Amount"]
                                    ].map(([key, label]) => (

                                        <label key={key}>

                                            {label}

                                            <input
                                                type={
                                                    key === "description"
                                                        ? "text"
                                                        : "number"
                                                }
                                                step={
                                                    key !== "description"
                                                        ? "0.0001"
                                                        : undefined
                                                }
                                                value={item[key]}
                                                disabled={busy}
                                                onChange={e =>
                                                    updateItem(
                                                        index,
                                                        key,
                                                        e.target.value
                                                    )
                                                }
                                            />

                                        </label>

                                    ))}

                                    <button
                                        type="button"
                                        className="button reject-button compact"
                                        disabled={busy}
                                        onClick={() => setItems(
                                            previous => previous.filter(
                                                (_, i) => i !== index
                                            )
                                        )}
                                    >
                                        Remove item
                                    </button>

                                </div>

                            ))}

                            <button
                                type="button"
                                className="button secondary compact"
                                disabled={busy || items.length >= 100}
                                onClick={() => setItems(previous => [

                                    ...previous,

                                    {
                                        id: null,
                                        description: "",
                                        quantity: "",
                                        unitPrice: "",
                                        amount: ""
                                    }
                                ])}
                            >
                                + Add line item
                            </button>

                        </>

                    )}

                    <label>

                        Reason

                        <textarea
                            value={reason}
                            required
                            maxLength={500}
                            disabled={busy}
                            onChange={e => setReason(e.target.value)}
                            placeholder="Explain your correction or decision"
                        />

                    </label>

                    {mode !== "edit" && (

                        <label className="decision-confirm">

                            <input
                                type="checkbox"
                                required
                                checked={confirmed}
                                disabled={busy}
                                onChange={e =>
                                    setConfirmed(e.target.checked)}
                            />

                            {mode === "approve"

                                ? "I compared the extracted information with the original invoice."

                                : "I confirm this invoice should be rejected."}

                        </label>

                    )}

                    <div className="decision-toolbar">

                        <button
                            type="button"
                            className="button secondary compact"
                            disabled={busy}
                            onClick={() => setMode(null)}
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            className="button primary compact"
                            disabled={
                                blocked ||
                                !reason.trim() ||
                                (mode !== "edit" && !confirmed)
                            }
                        >

                            {busy

                                ? "Saving..."

                                : mode === "edit"

                                    ? "Save & revalidate"

                                    : "Confirm decision"}

                        </button>

                    </div>

                </form>

            )}

        </section>
    );
}