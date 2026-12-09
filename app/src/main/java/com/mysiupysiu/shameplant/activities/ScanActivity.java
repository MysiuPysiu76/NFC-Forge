package com.mysiupysiu.shameplant.activities;

import android.app.Activity;
import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.nfc.tech.IsoDep;
import android.nfc.tech.MifareClassic;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.NfcA;
import android.nfc.tech.NfcB;
import android.nfc.tech.NfcBarcode;
import android.nfc.tech.NfcF;
import android.nfc.tech.NfcV;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.mysiupysiu.shameplant.store.SavedTagStore;
import com.mysiupysiu.shameplant.layouts.ScanLayout;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public class ScanActivity extends Activity {

    private NfcAdapter nfcAdapter;
    private ScanLayout scanLayout;
    private final AtomicBoolean waitingForTag = new AtomicBoolean(true);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable noTagHint = () -> {
        if (waitingForTag.get()) {
            scanLayout.showNoTagDetected();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        scanLayout = new ScanLayout(this);
        scanLayout.setOnScanAgainListener(() -> {
            waitingForTag.set(true);
            scanLayout.showWaitingState();
            scheduleNoTagHint();
        });
        scanLayout.setOnSaveTagListener((id, data) -> {
            SavedTagStore.save(this, id, data);
            scanLayout.showSavedState();
        });
        setContentView(scanLayout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        waitingForTag.set(true);
        scanLayout.showWaitingState();
        scheduleNoTagHint();

        int flags = NfcAdapter.FLAG_READER_NFC_A
                | NfcAdapter.FLAG_READER_NFC_B
                | NfcAdapter.FLAG_READER_NFC_F
                | NfcAdapter.FLAG_READER_NFC_V
                | NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS;
        nfcAdapter.enableReaderMode(this, this::onTagDiscovered, flags, null);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(noTagHint);
        nfcAdapter.disableReaderMode(this);
        super.onPause();
    }

    private void onTagDiscovered(Tag tag) {
        if (!waitingForTag.compareAndSet(true, false)) {
            return;
        }
        handler.removeCallbacks(noTagHint);

        String id = toHex(tag.getId());
        String details = readTag(tag);
        runOnUiThread(() -> scanLayout.showTagResult(id, details));
    }

    private void scheduleNoTagHint() {
        handler.removeCallbacks(noTagHint);
        handler.postDelayed(noTagHint, 10000);
    }

    private String readTag(Tag tag) {
        StringBuilder result = new StringBuilder();
        result.append("NFC technologies:\n");
        String[] technologies = tag.getTechList();
        for (String technology : technologies) {
            result.append("• ").append(technology).append('\n');
        }
        result.append('\n');
        appendTechnologyDetails(result, tag);

        Ndef ndef = Ndef.get(tag);
        if (ndef == null) {
            return result.append("NDEF: this tag does not expose NDEF data.").toString().trim();
        }

        result.append("NDEF:\n")
                .append("Tag type: ").append(ndef.getType()).append('\n')
                .append("Maximum capacity: ").append(ndef.getMaxSize()).append(" bytes\n")
                .append("Writable: ").append(ndef.isWritable() ? "yes" : "no").append('\n');

        try {
            ndef.connect();
            NdefMessage message = ndef.getNdefMessage();
            if (message == null || message.getRecords().length == 0) {
                return result.append("No NDEF records are stored on this tag.").toString().trim();
            }

            NdefRecord[] records = message.getRecords();
            result.append("Record count: ").append(records.length).append("\n\n");
            for (int i = 0; i < records.length; i++) {
                appendRecordDetails(result, i + 1, records[i]);
            }
        } catch (IOException | FormatException exception) {
            result.append("Could not read the NDEF message: ").append(exception.getClass().getSimpleName());
        } finally {
            try {
                ndef.close();
            } catch (IOException ignored) {
            }
        }
        return result.toString().trim();
    }

    private void appendTechnologyDetails(StringBuilder result, Tag tag) {
        NfcA nfcA = NfcA.get(tag);
        if (nfcA != null) {
            result.append("NFC-A:\n")
                    .append("ATQA: ").append(toHex(nfcA.getAtqa())).append('\n')
                    .append("SAK: ").append(String.format(Locale.ROOT, "0x%04X", nfcA.getSak() & 0xFFFF)).append('\n')
                    .append("Max transceive length: ").append(nfcA.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        NfcB nfcB = NfcB.get(tag);
        if (nfcB != null) {
            result.append("NFC-B:\n")
                    .append("Application data: ").append(toHex(nfcB.getApplicationData())).append('\n')
                    .append("Protocol info: ").append(toHex(nfcB.getProtocolInfo())).append('\n')
                    .append("Max transceive length: ").append(nfcB.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        NfcF nfcF = NfcF.get(tag);
        if (nfcF != null) {
            result.append("NFC-F:\n")
                    .append("Manufacturer: ").append(toHex(nfcF.getManufacturer())).append('\n')
                    .append("System code: ").append(toHex(nfcF.getSystemCode())).append('\n')
                    .append("Max transceive length: ").append(nfcF.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        NfcV nfcV = NfcV.get(tag);
        if (nfcV != null) {
            result.append("NFC-V:\n")
                    .append("DSF ID: ").append(String.format(Locale.ROOT, "0x%02X", nfcV.getDsfId() & 0xFF)).append('\n')
                    .append("Response flags: ").append(String.format(Locale.ROOT, "0x%02X", nfcV.getResponseFlags() & 0xFF)).append('\n')
                    .append("Max transceive length: ").append(nfcV.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        IsoDep isoDep = IsoDep.get(tag);
        if (isoDep != null) {
            result.append("ISO-DEP:\n")
                    .append("Historical bytes: ").append(toHex(isoDep.getHistoricalBytes())).append('\n')
                    .append("Higher-layer response: ").append(toHex(isoDep.getHiLayerResponse())).append('\n')
                    .append("Extended APDU support: ").append(isoDep.isExtendedLengthApduSupported() ? "yes" : "no").append('\n')
                    .append("Max transceive length: ").append(isoDep.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        MifareClassic classic = MifareClassic.get(tag);
        if (classic != null) {
            result.append("MIFARE Classic:\n")
                    .append("Type: ").append(mifareClassicType(classic.getType())).append('\n')
                    .append("Size: ").append(classic.getSize()).append(" bytes\n")
                    .append("Sectors: ").append(classic.getSectorCount()).append('\n')
                    .append("Blocks: ").append(classic.getBlockCount()).append("\n\n");
        }

        MifareUltralight ultralight = MifareUltralight.get(tag);
        if (ultralight != null) {
            result.append("MIFARE Ultralight:\n")
                    .append("Type: ").append(ultralight.getType()).append('\n')
                    .append("Max transceive length: ").append(ultralight.getMaxTransceiveLength()).append(" bytes\n\n");
        }

        NfcBarcode barcode = NfcBarcode.get(tag);
        if (barcode != null) {
            result.append("NFC Barcode:\n")
                    .append("Typ: ").append(barcode.getType()).append('\n')
                    .append("Kod: ").append(toHex(barcode.getBarcode())).append("\n\n");
        }
    }

    private String mifareClassicType(int type) {
        switch (type) {
            case MifareClassic.TYPE_CLASSIC:
                return "Classic";
            case MifareClassic.TYPE_PLUS:
                return "Plus";
            case MifareClassic.TYPE_PRO:
                return "Pro";
            default:
                return "Unknown";
        }
    }

    private void appendRecordDetails(StringBuilder result, int index, NdefRecord record) {
        byte[] type = record.getType();
        byte[] recordId = record.getId();
        byte[] payload = record.getPayload();

        result.append("Record ").append(index).append('\n')
                .append("TNF: ").append(tnfName(record.getTnf())).append('\n')
                .append("Type: ").append(type.length == 0 ? "(none)" : new String(type, StandardCharsets.UTF_8)).append('\n')
                .append("Record ID: ").append(recordId.length == 0 ? "(none)" : toHex(recordId)).append('\n')
                .append("Payload size: ").append(payload.length).append(" bytes\n");

        String decodedValue = decodeRecord(record);
        if (!decodedValue.isEmpty()) {
            result.append("Decoded value: ").append(decodedValue).append('\n');
        }
        if (payload.length > 0) {
                result.append("Payload (hex): ").append(toHex(payload)).append('\n');
        }
        result.append('\n');
    }

    private String decodeRecord(NdefRecord record) {
        byte[] payload = record.getPayload();
        if (record.getTnf() == NdefRecord.TNF_WELL_KNOWN
                && Arrays.equals(record.getType(), NdefRecord.RTD_TEXT)
                && payload.length > 1) {
            int status = payload[0] & 0xFF;
            int languageLength = status & 0x3F;
            int textStart = 1 + languageLength;
            if (textStart <= payload.length) {
                Charset charset = (status & 0x80) == 0
                        ? StandardCharsets.UTF_8 : StandardCharsets.UTF_16;
                return new String(payload, textStart, payload.length - textStart, charset);
            }
        }

        if (record.getTnf() == NdefRecord.TNF_WELL_KNOWN
                && Arrays.equals(record.getType(), NdefRecord.RTD_URI)) {
            android.net.Uri uri = record.toUri();
            if (uri != null) {
                return uri.toString();
            }
        }

        if (record.getTnf() == NdefRecord.TNF_ABSOLUTE_URI) {
            return new String(record.getType(), StandardCharsets.UTF_8);
        }
        return "";
    }

    private String tnfName(short tnf) {
        switch (tnf) {
            case NdefRecord.TNF_EMPTY:
                return "empty";
            case NdefRecord.TNF_WELL_KNOWN:
                return "well-known";
            case NdefRecord.TNF_MIME_MEDIA:
                return "MIME media";
            case NdefRecord.TNF_ABSOLUTE_URI:
                return "absolute URI";
            case NdefRecord.TNF_EXTERNAL_TYPE:
                return "external type";
            case NdefRecord.TNF_UNKNOWN:
                return "unknown";
            case NdefRecord.TNF_UNCHANGED:
                return "unchanged";
            default:
                return "reserved (" + tnf + ")";
        }
    }

    private String toHex(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "(none)";
        }
        StringBuilder hex = new StringBuilder();
        for (byte value : bytes) {
            if (hex.length() > 0) {
                hex.append(':');
            }
            hex.append(String.format(Locale.ROOT, "%02X", value & 0xFF));
        }
        return hex.toString();
    }
}
