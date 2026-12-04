
package com.yurphagames.thesocialcode.interactionmanagement.datamappinglayer;

import com.yurphagames.thesocialcode.interactionmanagement.domainlayer.Interaction;
import com.yurphagames.thesocialcode.interactionmanagement.presentationlayer.models.CommentInteractionResponseModel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InteractionMapper {

    public CommentInteractionResponseModel entityToResponseModel(Interaction interaction) {
        if (interaction == null) return null;

        CommentInteractionResponseModel responseModel = new CommentInteractionResponseModel();

        if (interaction.getUserHandleInteracted() != null
                && !interaction.getUserHandleInteracted().isEmpty()) {
            responseModel.setInteractedUserhandle(interaction.getUserHandleInteracted());
        }

        if (interaction.getUserHandlePoster() != null
                && !interaction.getUserHandlePoster().isEmpty()) {
            responseModel.setPosterUserhandle(interaction.getUserHandlePoster());
        }

        if (interaction.getType() != null) {
            responseModel.setType(interaction.getType());
        }

        if (interaction.getContent() != null
                && !interaction.getContent().isEmpty()) {
            responseModel.setContent(interaction.getContent());
        }

        responseModel.setCmid(interaction.getId());

        return responseModel;
    }

    public List<CommentInteractionResponseModel> entityToResponseModelList(List<Interaction> interactions) {
        if (interactions == null) return List.of();

        return interactions.stream()
                .map(this::entityToResponseModel)
                .collect(Collectors.toList());
    }
}
