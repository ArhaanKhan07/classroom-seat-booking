/**
 * Classroom Seat Booking System - Interactive Frontend Controller
 * Handles 40-seat interactive layout selection, filtering, quick-booking,
 * clipboard copy, and confirmation modals.
 */
document.addEventListener('DOMContentLoaded', () => {
    initSeatLayout();
    initBookPageSeatPicker();
    initCopyButtons();
    initBookingDetailsModal();
    initUsnUppercaseInputs();
});

function initSeatLayout() {
    const grid = document.getElementById('classroomSeatGrid');
    if (!grid) {
        return;
    }

    const seatTiles = Array.from(grid.querySelectorAll('.seat-tile'));
    const emptyHint = document.getElementById('seatInspectorEmpty');
    const availablePanel = document.getElementById('seatInspectorAvailable');
    const bookedPanel = document.getElementById('seatInspectorBooked');

    const selectedSeatBadge = document.getElementById('selectedSeatNumber');
    const selectedSeatPosition = document.getElementById('selectedSeatPosition');
    const proceedBookBtn = document.getElementById('proceedToBookBtn');

    const bookedSeatBadge = document.getElementById('bookedSeatNumber');
    const bookedOccupantName = document.getElementById('bookedOccupantName');
    const bookedOccupantUsn = document.getElementById('bookedOccupantUsn');
    const bookedReference = document.getElementById('bookedReferenceCode');
    const cancelOccupiedBtn = document.getElementById('cancelOccupiedBtn');

    const filterButtons = document.querySelectorAll('[data-seat-filter]');
    const seatSearchInput = document.getElementById('seatSearchInput');

    function clearSelection() {
        seatTiles.forEach(tile => tile.classList.remove('seat-selected'));
    }

    function selectTile(tile) {
        const seatNumber = tile.dataset.seatNumber;
        const status = tile.dataset.seatStatus;
        const rowNum = tile.dataset.rowNumber;
        const colNum = tile.dataset.colNumber;

        clearSelection();
        emptyHint.classList.add('d-none');

        if (status === 'AVAILABLE') {
            tile.classList.add('seat-selected');
            bookedPanel.classList.add('d-none');
            availablePanel.classList.remove('d-none');

            selectedSeatBadge.textContent = seatNumber;
            selectedSeatPosition.textContent = `Row ${rowNum}, Column ${colNum}`;
            proceedBookBtn.href = `/book?seat=${encodeURIComponent(seatNumber)}`;
        } else {
            availablePanel.classList.add('d-none');
            bookedPanel.classList.remove('d-none');

            bookedSeatBadge.textContent = seatNumber;
            bookedOccupantName.textContent = tile.dataset.occupantName || 'Assigned Student';
            bookedOccupantUsn.textContent = tile.dataset.occupantUsn || '-';
            const ref = tile.dataset.bookingRef || '';
            bookedReference.textContent = ref || '-';
            cancelOccupiedBtn.href = ref
                ? `/cancel?identifier=${encodeURIComponent(ref)}`
                : '/cancel';
        }
    }

    seatTiles.forEach(tile => {
        tile.addEventListener('click', () => selectTile(tile));
    });

    // Support preselected seat via URL query parameter
    const preselected = grid.dataset.preselectedSeat;
    if (preselected) {
        const matchingTile = seatTiles.find(t => t.dataset.seatNumber === preselected);
        if (matchingTile) {
            selectTile(matchingTile);
        }
    }

    // Filter seats by status
    let activeFilter = 'ALL';
    function applySeatFilters() {
        const query = seatSearchInput ? seatSearchInput.value.trim().toUpperCase() : '';
        seatTiles.forEach(tile => {
            const matchesStatus = activeFilter === 'ALL' || tile.dataset.seatStatus === activeFilter;
            const matchesSearch = !query || tile.dataset.seatNumber.includes(query);
            tile.classList.toggle('seat-dimmed', !(matchesStatus && matchesSearch));
        });
    }

    filterButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            filterButtons.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            activeFilter = btn.dataset.seatFilter;
            applySeatFilters();
        });
    });

    if (seatSearchInput) {
        seatSearchInput.addEventListener('input', applySeatFilters);
    }
}

function initBookPageSeatPicker() {
    const seatSelect = document.getElementById('seatNumberSelect');
    const quickSeatChips = document.querySelectorAll('.quick-seat-chip');
    const previewCode = document.getElementById('bookingSeatPreviewCode');

    if (!seatSelect) {
        return;
    }

    function syncPreview() {
        const val = seatSelect.value;
        if (previewCode) {
            previewCode.textContent = val || 'None';
        }
        quickSeatChips.forEach(chip => {
            const isSelected = chip.dataset.seat === val;
            chip.classList.toggle('seat-selected', isSelected);
        });
    }

    seatSelect.addEventListener('change', syncPreview);

    quickSeatChips.forEach(chip => {
        if (chip.dataset.available === 'true') {
            chip.addEventListener('click', () => {
                seatSelect.value = chip.dataset.seat;
                syncPreview();
            });
        }
    });

    syncPreview();
}

function initCopyButtons() {
    const copyBtns = document.querySelectorAll('[data-copy-target]');
    copyBtns.forEach(btn => {
        btn.addEventListener('click', async () => {
            const target = document.getElementById(btn.dataset.copyTarget);
            if (!target) {
                return;
            }
            const text = target.textContent.trim();
            try {
                await navigator.clipboard.writeText(text);
                const originalHtml = btn.innerHTML;
                btn.innerHTML = '<i class="bi bi-check2 me-1"></i>Copied!';
                btn.classList.add('btn-success');
                btn.classList.remove('btn-outline-secondary');
                setTimeout(() => {
                    btn.innerHTML = originalHtml;
                    btn.classList.remove('btn-success');
                    btn.classList.add('btn-outline-secondary');
                }, 1800);
            } catch (err) {
                console.warn('Clipboard copy unavailable', err);
            }
        });
    });
}

function initBookingDetailsModal() {
    const modalEl = document.getElementById('bookingDetailsModal');
    if (!modalEl) {
        return;
    }

    modalEl.addEventListener('show.bs.modal', event => {
        const trigger = event.relatedTarget;
        if (!trigger) {
            return;
        }
        document.getElementById('modalRef').textContent = trigger.dataset.ref || '-';
        document.getElementById('modalStudent').textContent = trigger.dataset.student || '-';
        document.getElementById('modalUsn').textContent = trigger.dataset.usn || '-';
        document.getElementById('modalDept').textContent = trigger.dataset.dept || '-';
        document.getElementById('modalSem').textContent = trigger.dataset.sem ? `Semester ${trigger.dataset.sem}` : '-';
        document.getElementById('modalSeat').textContent = trigger.dataset.seat || '-';
        document.getElementById('modalDate').textContent = trigger.dataset.date || '-';

        const status = trigger.dataset.status || '';
        const statusEl = document.getElementById('modalStatus');
        statusEl.textContent = status;
        statusEl.className = status === 'CONFIRMED' ? 'badge badge-confirmed' : 'badge badge-cancelled';

        const fullPageLink = document.getElementById('modalFullDetailsLink');
        if (fullPageLink && trigger.dataset.ref) {
            fullPageLink.href = `/bookings/${encodeURIComponent(trigger.dataset.ref)}`;
        }
    });
}

function initUsnUppercaseInputs() {
    document.querySelectorAll('.uppercase-input').forEach(input => {
        input.addEventListener('input', () => {
            const start = input.selectionStart;
            const end = input.selectionEnd;
            input.value = input.value.toUpperCase();
            if (start !== null && end !== null) {
                input.setSelectionRange(start, end);
            }
        });
    });
}
