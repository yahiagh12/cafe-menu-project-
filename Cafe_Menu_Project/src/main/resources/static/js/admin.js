document.addEventListener('DOMContentLoaded', function() {
    $(document).on('click', '.servir-btn', function() {
        const button = $(this);
        const orderId = button.data('id');
        const row = $('#commande-' + orderId);

        // Show loading state
        button.html('<i class="fas fa-spinner fa-spin"></i>');
        button.prop('disabled', true);

        $.ajax({
            url: '/admin/servir/' + orderId,
            type: 'POST',
            headers: {
                'X-CSRF-TOKEN': $('meta[name="_csrf"]').attr('content')
            },
            success: function(response) {

                const newRow = row.clone();


                newRow.find('td:last').remove();


                newRow.find('td:nth-child(3)').text('Servie');


                newRow.addClass('served');

                $('#serviesTable tbody').append(newRow);

                row.fadeOut(300, function() {
                    $(this).remove();
                });
            },
            error: function(xhr) {
                alert('Erreur: ' + xhr.responseText);
                button.html('<i class="fas fa-check"></i> Servir');
                button.prop('disabled', false);
            }
        });
    });
});