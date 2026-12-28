name: Discord Build Logs

on:
  workflow_run:
    workflows:
      - Build RUBY Client
      - Build RUBY Launcher
    types: [completed]

permissions:
  actions: read
  contents: read

jobs:
  notify-discord:
    runs-on: ubuntu-latest
    steps:
      - name: Download workflow logs
        env:
          GH_TOKEN: ${{ github.token }}
          RUN_ID: ${{ github.event.workflow_run.id }}
          REPOSITORY: ${{ github.repository }}
        run: |
          mkdir -p logs
          curl --fail --silent --show-error --location \
            -H "Authorization: Bearer $GH_TOKEN" \
            -H "Accept: application/vnd.github+json" \
            "https://api.github.com/repos/$REPOSITORY/actions/runs/$RUN_ID/logs" \
            -o logs.zip
          unzip -oq logs.zip -d logs
          find logs -type f -name '*.txt' -print0 | sort -z | xargs -0 -r cat > combined.log
          if [ ! -s combined.log ]; then
            echo "GitHub returned no text logs. Open the workflow run for details." > combined.log
          fi
          tail -c 7000000 combined.log > discord-build-logs.txt

      - name: Send polished build card and logs to Discord
        env:
          DISCORD_WEBHOOK_URL: ${{ secrets.DISCORD_WEBHOOK_URL }}
          WORKFLOW: ${{ github.event.workflow_run.name }}
          CONCLUSION: ${{ github.event.workflow_run.conclusion }}
          BRANCH: ${{ github.event.workflow_run.head_branch }}
          COMMIT: ${{ github.event.workflow_run.head_sha }}
          ACTOR: ${{ github.event.workflow_run.actor.login }}
          RUN_ID: ${{ github.event.workflow_run.id }}
          RUN_URL: ${{ github.event.workflow_run.html_url }}
          REPOSITORY: ${{ github.repository }}
          EVENT: ${{ github.event.workflow_run.event }}
        run: |
          if [ -z "$DISCORD_WEBHOOK_URL" ]; then
            echo "::error::DISCORD_WEBHOOK_URL is missing or unavailable."
            exit 1
          fi

          SHORT_COMMIT="${COMMIT:0:7}"
          COMMIT_URL="https://github.com/$REPOSITORY/commit/$COMMIT"
          ARTIFACT_URL="$RUN_URL#artifacts"
          REPO_URL="https://github.com/$REPOSITORY"
          if [ "$WORKFLOW" = "Build RUBY Launcher" ] && [ "$CONCLUSION" = "success" ]; then
            BUILD_URL="https://github.com/$REPOSITORY/releases"
            BUILD_LABEL="RUBY Launcher releases"
          else
            BUILD_URL="$ARTIFACT_URL"
            BUILD_LABEL="Download build artifact"
          fi

          if [ "$CONCLUSION" = "success" ]; then
            TITLE="Build succeeded: $WORKFLOW"
            STATUS="Build completed successfully — the build is ready."
          else
            TITLE="Build $CONCLUSION: $WORKFLOW"
            STATUS="Build did not complete successfully. Open the Actions run to inspect the result."
          fi

          jq -n \
            --arg title "$TITLE" \
            --arg status "$STATUS" \
            --arg branch "$BRANCH" \
            --arg commit "$SHORT_COMMIT" \
            --arg commitUrl "$COMMIT_URL" \
            --arg actor "$ACTOR" \
            --arg run "$RUN_URL" \
            --arg repo "$REPO_URL" \
            --arg build "$BUILD_URL" \
            --arg buildLabel "$BUILD_LABEL" \
            --arg runId "$RUN_ID" \
            --arg workflow "$WORKFLOW" \
            --arg event "$EVENT" \
            '{
              username: "GitHub",
              avatar_url: "https://github.githubassets.com/images/modules/logos_page/GitHub-Mark.png",
              embeds: [{
                author: {
                  name: $repo,
                  url: $repo,
                  icon_url: "https://raw.githubusercontent.com/SolarionDevs/Ruby-Client/main/src/main/resources/assets/cero/icon.png"
                },
                title: $title,
                url: $run,
                description: ($status + "\\n\\n[Open build in Actions](" + $run + ")  •  [ " + $buildLabel + " ](" + $build + ")"),
                fields: [
                  {name:"Branch",value:("`" + $branch + "`"),inline:true},
                  {name:"Commit",value:("[`" + $commit + "`](" + $commitUrl + ")"),inline:true},
                  {name:"Triggered by",value:$actor,inline:true},
                  {name:"Workflow",value:$workflow,inline:true},
                  {name:"Run ID",value:$runId,inline:true},
                  {name:"Event",value:$event,inline:true}
                ],
                footer:{text:"In GitHub Actions"}
              }],
              allowed_mentions:{parse:[]}
            }' > payload.json

          curl --fail --silent --show-error \
            --form-string "payload_json=$(cat payload.json)" \
            -F "files[0]=@discord-build-logs.txt;filename=RUBY-build-logs.txt" \
            "$DISCORD_WEBHOOK_URL"
