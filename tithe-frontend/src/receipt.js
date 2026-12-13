import { jsPDF } from 'jspdf';
import api from './api';
import i18n from './i18n';

/** Fetches the receipt from the API and downloads it as a PDF in the current UI language. */
export async function downloadReceipt(id) {
  const { data: r } = await api.get(`/tithes/${id}/receipt`);
  const t = (k) => i18n.t(`receiptPdf.${k}`);
  const doc = new jsPDF();

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(20);
  doc.text('SDA', 105, 22, { align: 'center' });
  doc.setFontSize(14);
  doc.text(t('title'), 105, 32, { align: 'center' });
  doc.line(20, 37, 190, 37);

  const rows = [
    [t('number'), r.receiptNumber],
    [t('date'), new Date(r.date).toLocaleString()],
    [t('payer'), r.payerName],
    [t('church'), r.churchName],
    [t('amount'), `${Number(r.amount).toLocaleString()} ${r.currency}`],
    [t('method'), i18n.t(`methods.${r.method}`)],
    [t('recordedBy'), r.recordedBy || '-'],
  ];
  let y = 52;
  doc.setFontSize(12);
  rows.forEach(([k, v]) => {
    doc.setFont('helvetica', 'bold');
    doc.text(`${k}:`, 20, y);
    doc.setFont('helvetica', 'normal');
    doc.text(String(v), 78, y);
    y += 11;
  });
  doc.line(20, y, 190, y);
  doc.setFont('helvetica', 'italic');
  doc.text(t('thanks'), 105, y + 12, { align: 'center' });
  doc.save(`${r.receiptNumber}.pdf`);
}
